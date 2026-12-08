package app;

import javax.swing.JFrame;

/** Application entry point. */
public class Main {
    public static void main(String[] args) {
        final AppBuilder appBuilder = new AppBuilder();
        final JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addLoggedInView()
                .addSongCollectionView()
                .addLibraryView()
                .addGeneratePlaylistView()
                .addAnalyzeTracksView()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addSpotifyUseCases()
                .addSearchTracksUseCase()
                .addLibraryUseCase()
                .addSpotifyLibraryUseCases()
                .addGeneratePlaylistUseCase()
                .addAnalyzeTracksUseCase()
                .addExportSpotifyPlaylistUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
