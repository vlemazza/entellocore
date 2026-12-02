package it.vle.entellocore.model.post;

import java.nio.file.Path;
import java.util.List;

public class ExtractedPostBilibili extends ExtractedPost{
    public ExtractedPostBilibili(String author, String text, List<Path> media, Long timestamp) {
        super(author, text, media, timestamp);
    }

}
