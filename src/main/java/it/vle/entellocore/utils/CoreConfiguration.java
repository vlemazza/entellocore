package it.vle.entellocore.utils;

import java.nio.file.Files;
import java.nio.file.Path;

public final class CoreConfiguration {

    private static final String GALLERY_DL_CONFIG = "GALLERY_DL_CONFIG";
    private static final String YTDLP_MAX_VIDEO_DURATION_SECONDS = "YTDLP_MAX_VIDEO_DURATION_SECONDS";
    private static final long DEFAULT_YTDLP_MAX_VIDEO_DURATION_SECONDS = 600;

    private CoreConfiguration() {
    }

    public static Path galleryDlConfigPath() {
        String configuredPath = System.getenv(GALLERY_DL_CONFIG);

        if (configuredPath == null || configuredPath.isBlank()) {
            throw new IllegalStateException("Missing GALLERY_DL_CONFIG");
        }

        Path path = Path.of(configuredPath);
        if (!path.isAbsolute()) {
            throw new IllegalStateException("GALLERY_DL_CONFIG must be an absolute path");
        }

        path = path.normalize();
        if (!Files.isReadable(path)) {
            throw new IllegalStateException("Gallery-dl config is missing: " + path);
        }

        return path;
    }

    public static long youtubeDlMaxVideoDurationSeconds() {
        String configuredValue = System.getenv(YTDLP_MAX_VIDEO_DURATION_SECONDS);
        if (configuredValue == null || configuredValue.isBlank()) {
            return DEFAULT_YTDLP_MAX_VIDEO_DURATION_SECONDS;
        }

        try {
            long seconds = Long.parseLong(configuredValue.trim());
            return seconds > 0 ? seconds : DEFAULT_YTDLP_MAX_VIDEO_DURATION_SECONDS;
        } catch (NumberFormatException exception) {
            return DEFAULT_YTDLP_MAX_VIDEO_DURATION_SECONDS;
        }
    }
}
