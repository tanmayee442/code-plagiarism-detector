package com.plagiarism.parser;

import java.util.*;
import java.util.regex.*;

public class FileParser {

    // Keywords stripped so variable renames don't fool the detector
    private static final Set<String> JAVA_KEYWORDS = Set.of(
        "public","private","protected","class","interface","extends","implements",
        "void","int","double","float","boolean","String","return","new","if","else",
        "for","while","do","switch","case","break","continue","import","package",
        "static","final","try","catch","finally","throw","throws","null","true","false"
    );

    private static final Set<String> CPP_KEYWORDS = Set.of(
        "int","double","float","char","bool","void","return","if","else","for",
        "while","do","switch","case","break","continue","class","struct","public",
        "private","protected","new","delete","include","using","namespace","nullptr",
        "true","false","const","static","virtual","override"
    );

    /** Returns a list of meaningful tokens from source code */
    public List<String> tokenize(String code, String language) {
        // Strip comments
        String cleaned = code
            .replaceAll("//[^\n]*", " ")          // single-line
               
            .replaceAll("(?s)/\\*.*?\\*/", " ")   // multi-line
            .replaceAll("#[^\n]*", " ")            // C++ preprocessor
            .toLowerCase();

        Set<String> keywords = "java".equalsIgnoreCase(language) ? JAVA_KEYWORDS : CPP_KEYWORDS;

        List<String> tokens = new ArrayList<>();
        Matcher m = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*|[0-9]+|[+\\-*/=<>!&|]{1,2}")
                           .matcher(cleaned);
        while (m.find()) {
            String token = m.group();
            if (!keywords.contains(token)) {
                tokens.add(token);
            }
        }
        return tokens;
    }

    public String detectLanguage(String filename) {
        return filename.endsWith(".java") ? "java" : "cpp";
    }
}