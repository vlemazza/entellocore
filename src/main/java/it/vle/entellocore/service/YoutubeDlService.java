package it.vle.entellocore.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.vle.entellocore.exception.ContentExtractionException;
import it.vle.entellocore.model.ContentExtractionResult;
import it.vle.entellocore.model.post.ExtractedPost;
import it.vle.entellocore.model.SocialService;
import it.vle.entellocore.parser.MetadataParser;
import it.vle.entellocore.parser.MetadataParserFactory;
import it.vle.entellocore.service.process.ExternalProcessRunner;
import it.vle.entellocore.utils.CoreConfiguration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class YoutubeDlService implements ContentService {

    private static final Logger LOGGER = Logger.getLogger(YoutubeDlService.class.getName());

    private static final Duration PROCESS_TIMEOUT = Duration.ofMinutes(5);
    private static final String FORMAT = "bv[height<=720][vcodec^=avc1]+ba[acodec^=mp4a]/b[height<=720][vcodec^=avc1]";

    private final String ytDlpCommand;
    private final long maxVideoDurationSeconds;
    private final ObjectMapper mapper = new ObjectMapper();
    private final MetadataParserFactory parserFactory = new MetadataParserFactory();

    public YoutubeDlService() {
        this.ytDlpCommand = "yt-dlp";
        this.maxVideoDurationSeconds = CoreConfiguration.youtubeDlMaxVideoDurationSeconds();
    }

    @Override
    public ContentExtractionResult extract(String url, SocialService service) throws ContentExtractionException {

        Path directory = null;
        ExtractedPost post = null;
        boolean extractionCompleted = false;

        try {
            directory = Files.createTempDirectory("ytdlp-");
            String processOutput = ExternalProcessRunner.run(
                    this.buildCommand(url, directory),
                    PROCESS_TIMEOUT,
                    "yt-dlp failed"
            );

            List<Path> infoFiles = findInfoFiles(directory);
            if (infoFiles.isEmpty()) {
                if (processOutput.contains("does not pass filter")) {
                    return new ContentExtractionResult.Skipped(
                            "Video exceeds the configured maximum duration of " + maxVideoDurationSeconds + " seconds"
                    );
                }
                throw new ContentExtractionException("yt-dlp returned no video metadata");
            }
            MetadataParser parser = parserFactory.getParser(service);
            post = parser.parse(mapper.readTree(infoFiles.getFirst().toFile()));
            post.addTemporaryDirectory(directory);
            List<Path> media;
            try (Stream<Path> files = Files.list(directory)) {
                media = files.filter(Files::isRegularFile)
                        .filter(path -> !path.getFileName().toString().endsWith(".info.json"))
                        .toList();
            }
            if (media.isEmpty()) {
                throw new ContentExtractionException("No video downloaded");
            }

            post.replaceMedia(media);
            extractionCompleted = true;
            return new ContentExtractionResult.Extracted(post);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ContentExtractionException("yt-dlp was interrupted", exception);
        } catch (IOException exception) {
            throw new ContentExtractionException("Unable to extract video with yt-dlp", exception);
        } finally {
            if (!extractionCompleted && directory != null) {
                try {
                    if (post != null) {
                        post.close();
                    } else {
                        this.deleteDirectory(directory);
                    }
                } catch (IOException cleanupException) {
                    LOGGER.log(Level.WARNING, "Unable to remove temporary yt-dlp files", cleanupException);
                }
            }
        }
    }

    List<String> buildCommand(String url, Path directory) {
        return List.of(
                ytDlpCommand,
                "--no-warnings",
                "--no-playlist",
                "--write-info-json",
                "--match-filter", "duration <= " + maxVideoDurationSeconds,
                "--format", FORMAT,
                "--merge-output-format", "mp4",
                "--output", directory.resolve("%(id)s.%(ext)s").toString(),
                url
        );
    }

    private List<Path> findInfoFiles(Path directory) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(path -> path.getFileName().toString().endsWith(".info.json")).toList();
        }
    }

    private void deleteDirectory(Path directory) throws IOException {
        try (Stream<Path> paths = Files.walk(directory)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }
}