package data_access.spotify;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.SpotifyConnection;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.net.ssl.HttpsURLConnection;

public class SpotifyOAuthService {

    private static final String REDIRECT_URI =
            "http://127.0.0.1:8888/callback";

    private static final String AUTH_URL =
            "https://accounts.spotify.com/authorize";

    private static final String TOKEN_URL =
            "https://accounts.spotify.com/api/token";

    private static final String PROFILE_URL =
            "https://api.spotify.com/v1/me";

    private final String clientId;

    public SpotifyOAuthService(String clientId) {
        this.clientId = clientId;
    }

    public SpotifyConnection connect() throws Exception {

        if (clientId == null || clientId.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Spotify client ID is not configured.");
        }

        String state = randomString(32);
        String verifier = randomString(64);
        String challenge = createChallenge(verifier);

        AtomicReference<String> authorizationCode =
                new AtomicReference<>();

        AtomicReference<String> callbackState =
                new AtomicReference<>();

        AtomicReference<String> callbackError =
                new AtomicReference<>();

        CountDownLatch callbackReceived = new CountDownLatch(1);

        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8888), 0);

        server.createContext("/callback", exchange -> {

            try {
                if (!"GET".equalsIgnoreCase(
                        exchange.getRequestMethod())) {

                    exchange.sendResponseHeaders(405, -1);
                    return;
                }

                Map<String, String> parameters =
                        parseQuery(exchange.getRequestURI().getRawQuery());

                authorizationCode.set(parameters.get("code"));
                callbackState.set(parameters.get("state"));
                callbackError.set(parameters.get("error"));

                String message =
                        "Spotify authorization received. You can close this window.";

                byte[] response = message.getBytes(StandardCharsets.UTF_8);

                exchange.getResponseHeaders().set(
                        "Content-Type", "text/plain; charset=UTF-8");

                exchange.sendResponseHeaders(200, response.length);

                try (OutputStream output = exchange.getResponseBody()) {
                    output.write(response);
                }

            } finally {
                callbackReceived.countDown();
            }
        });

        server.start();

        try {
            String authorizationUrl =
                    AUTH_URL +
                            "?response_type=code" +
                            "&client_id=" + encode(clientId) +
                            "&redirect_uri=" + encode(REDIRECT_URI) +
                            "&scope=" + encode(
                            "user-read-private " +
                                    "user-library-read " +
                                    "playlist-read-private " +
                                    "playlist-read-collaborative " +
                                    "playlist-modify-private"
                    ) +

                            "&state=" + encode(state) +
                            "&code_challenge_method=S256" +
                            "&code_challenge=" + encode(challenge);

            if (!Desktop.isDesktopSupported()) {
                throw new IllegalStateException(
                        "Unable to open a browser on this system.");
            }

            Desktop.getDesktop().browse(new URI(authorizationUrl));

            boolean received = callbackReceived.await(
                    120, TimeUnit.SECONDS);

            if (!received) {
                throw new RuntimeException(
                        "Spotify authorization timed out.");
            }

            if (callbackError.get() != null) {
                throw new RuntimeException(
                        "Spotify authorization was denied: "
                                + callbackError.get());
            }

            if (!state.equals(callbackState.get())) {
                throw new RuntimeException(
                        "Invalid Spotify authorization state.");
            }

            if (authorizationCode.get() == null) {
                throw new RuntimeException(
                        "No authorization code was received.");
            }

            JsonObject tokenResponse = exchangeCode(
                    authorizationCode.get(), verifier);

            String accessToken =
                    tokenResponse.get("access_token").getAsString();

            String refreshToken = tokenResponse.has("refresh_token")
                    ? tokenResponse.get("refresh_token").getAsString()
                    : null;

            long expiresIn =
                    tokenResponse.get("expires_in").getAsLong();

            String scope = tokenResponse.has("scope")
                    ? tokenResponse.get("scope").getAsString()
                    : "";

            JsonObject profile = getProfile(accessToken);

            String spotifyUserId =
                    profile.get("id").getAsString();

            String displayName = profile.has("display_name")
                    && !profile.get("display_name").isJsonNull()
                    ? profile.get("display_name").getAsString()
                    : spotifyUserId;

            return new SpotifyConnection(
                    spotifyUserId,
                    displayName,
                    accessToken,
                    refreshToken,
                    System.currentTimeMillis() + expiresIn * 1000,
                    scope
            );

        } finally {
            server.stop(0);
        }
    }

    public SpotifyConnection refresh(SpotifyConnection existing)
            throws Exception {

        if (existing.getRefreshToken() == null) {
            throw new IllegalStateException(
                    "Spotify refresh token is unavailable.");
        }

        String body =
                "grant_type=refresh_token" +
                        "&refresh_token=" + encode(existing.getRefreshToken()) +
                        "&client_id=" + encode(clientId);

        JsonObject response = postForm(TOKEN_URL, body);

        String accessToken =
                response.get("access_token").getAsString();

        String refreshToken =
                response.has("refresh_token")
                        && !response.get("refresh_token").isJsonNull()
                        ? response.get("refresh_token").getAsString()
                        : existing.getRefreshToken();

        long expiresIn =
                response.get("expires_in").getAsLong();

        String scope = response.has("scope")
                && !response.get("scope").isJsonNull()
                ? response.get("scope").getAsString()
                : existing.getScope();

        return new SpotifyConnection(
                existing.getSpotifyUserId(),
                existing.getDisplayName(),
                accessToken,
                refreshToken,
                System.currentTimeMillis() + expiresIn * 1000,
                scope
        );
    }

    private JsonObject exchangeCode(
            String code, String verifier) throws Exception {

        String body =
                "grant_type=authorization_code" +
                        "&code=" + encode(code) +
                        "&redirect_uri=" + encode(REDIRECT_URI) +
                        "&client_id=" + encode(clientId) +
                        "&code_verifier=" + encode(verifier);

        return postForm(TOKEN_URL, body);
    }

    private JsonObject getProfile(String accessToken)
            throws Exception {

        URL url = new URL(PROFILE_URL);

        HttpsURLConnection connection =
                (HttpsURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setRequestProperty(
                "Authorization", "Bearer " + accessToken);

        return readJsonResponse(connection);
    }

    private JsonObject postForm(String endpoint, String body)
            throws Exception {

        URL url = new URL(endpoint);

        HttpsURLConnection connection =
                (HttpsURLConnection) url.openConnection();

        connection.setRequestMethod("POST");
        connection.setDoOutput(true);

        connection.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded");

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

        try (OutputStream output = connection.getOutputStream()) {
            output.write(bytes);
        }

        return readJsonResponse(connection);
    }

    private JsonObject readJsonResponse(
            HttpsURLConnection connection) throws Exception {

        int status = connection.getResponseCode();

        InputStream stream = status >= 200 && status < 300
                ? connection.getInputStream()
                : connection.getErrorStream();

        StringBuilder response = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        if (status < 200 || status >= 300) {
            throw new RuntimeException(
                    "Spotify returned HTTP " + status + ": " + response);
        }

        return new JsonParser()
                .parse(response.toString())
                .getAsJsonObject();
    }

    private String randomString(int length) {
        byte[] bytes = new byte[length];

        new SecureRandom().nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String createChallenge(String verifier)
            throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        byte[] hash = digest.digest(
                verifier.getBytes(StandardCharsets.US_ASCII));

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(hash);
    }

    private String encode(String value)
            throws UnsupportedEncodingException {

        return URLEncoder.encode(value, "UTF-8");
    }

    private Map<String, String> parseQuery(String query)
            throws UnsupportedEncodingException {

        Map<String, String> parameters = new HashMap<>();

        if (query == null) {
            return parameters;
        }

        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(parts[0], "UTF-8");

            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], "UTF-8")
                    : "";

            parameters.put(key, value);
        }

        return parameters;
    }
}