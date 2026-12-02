package it.vle.entellocore.service;

import it.vle.entellocore.exception.ContentExtractionException;
import it.vle.entellocore.model.ContentExtractionResult;
import it.vle.entellocore.model.SocialService;
import it.vle.entellocore.model.TextExtractionOutcome;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class EntelloContentExtractionEngine
        implements ContentExtractionEngine {

    private static final Logger LOGGER = Logger.getLogger(EntelloContentExtractionEngine.class.getName());

    private final ContentServiceFactory serviceFactory;
    private final SocialUrlResolver urlResolver =
            new SocialUrlResolver();

    public EntelloContentExtractionEngine() {
        this(new ContentServiceFactory());
    }

    public EntelloContentExtractionEngine(ContentServiceFactory serviceFactory) {

        this.serviceFactory = serviceFactory;
    }

    @Override
    public List<TextExtractionOutcome> extractFromText(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        List<TextExtractionOutcome> outcomes = new ArrayList<>();

        for (String rawUrl : SocialUrlExtractor.extractUrls(text)) {
            Optional<SocialUrlResolver.ResolvedSocialUrl> resolution = urlResolver.resolve(rawUrl);

            if (resolution.isEmpty()) {
                continue;
            }

            SocialUrlResolver.ResolvedSocialUrl resolved = resolution.get();

            try {
                ContentExtractionResult result = extractPost(resolved);
                switch (result) {
                    case ContentExtractionResult.Extracted extracted -> outcomes.add(
                            new TextExtractionOutcome.Success(resolved.originalUrl(), extracted.post())
                    );
                    case ContentExtractionResult.Skipped skipped -> LOGGER.info(
                            () -> "Skipping " + resolved.originalUrl() + ": " + skipped.reason()
                    );
                }
            } catch (ContentExtractionException exception) {
                outcomes.add(
                        new TextExtractionOutcome.Failure(
                                resolved.originalUrl(),
                                exception
                        )
                );
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        return List.copyOf(outcomes);
    }

    private ContentExtractionResult extractPost(SocialUrlResolver.ResolvedSocialUrl resolved) throws ContentExtractionException, IOException, InterruptedException {

        SocialService service = resolved.service();

        ContentService extractor = serviceFactory.createContentService(service);

        ContentExtractionResult result = extractor.extract(resolved.normalizedUrl(), service);
        if (result == null) {
            throw new ContentExtractionException("Extractor returned no result for URL: " + resolved.originalUrl());
        }
        return result;
    }
}