package org.example;

import java.util.Map;

public class Painting {
    public String id; // uuid
    public String title;
    public String author;
    public String canvas;
    public String paints;
    public Map<String,String> extra; // любые допполя

    public Painting() {}

    public String computeContentHash() {
        // слепок состояния картины
        String concat = id + "|" + title + "|" + author + "|" + canvas + "|" + paints;
        if (extra != null) concat += "|" + extra.toString();
        return HashUtil.sha256(concat);
    }


}
