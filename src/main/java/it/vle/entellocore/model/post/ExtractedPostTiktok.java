package it.vle.entellocore.model.post;

import java.nio.file.Path;
import java.util.List;

public class ExtractedPostTiktok extends ExtractedPost{
    public ExtractedPostTiktok(String author, String text, List<Path> media, Long timestamp) {
        super(author, text, media, timestamp);
    }

    public String getUrlProfile(){
        return "https://www.tiktok.com/@" + author;
    }

}
