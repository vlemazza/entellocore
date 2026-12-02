package it.vle.entellocore.model;

import it.vle.entellocore.model.post.ExtractedPost;

import java.util.Objects;

public sealed interface ContentExtractionResult
        permits ContentExtractionResult.Extracted, ContentExtractionResult.Skipped {

    record Extracted(ExtractedPost post) implements ContentExtractionResult {
        public Extracted {
            Objects.requireNonNull(post, "post");
        }
    }

    record Skipped(String reason) implements ContentExtractionResult {
        public Skipped {
            Objects.requireNonNull(reason, "reason");
            if (reason.isBlank()) {
                throw new IllegalArgumentException("Skip reason");
            }
        }
    }
}
