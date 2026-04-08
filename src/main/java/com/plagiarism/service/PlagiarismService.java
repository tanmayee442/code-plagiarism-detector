package com.plagiarism.service;

import com.plagiarism.algorithm.*;
import com.plagiarism.db.DatabaseManager;
import com.plagiarism.model.ComparisonResult;
import com.plagiarism.parser.FileParser;

import java.io.*;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.List;

public class PlagiarismService {
    private final FileParser parser = new FileParser();
    private final JaccardSimilarity jaccard = new JaccardSimilarity();
    private final CosineSimilarity cosine = new CosineSimilarity();
    private final LevenshteinDistance levenshtein = new LevenshteinDistance();

    public ComparisonResult compare(File file1, File file2) throws IOException, SQLException {
        String lang1 = parser.detectLanguage(file1.getName());
        String lang2 = parser.detectLanguage(file2.getName());

        String code1 = Files.readString(file1.toPath());
        String code2 = Files.readString(file2.toPath());

        List<String> tokens1 = parser.tokenize(code1, lang1);
        List<String> tokens2 = parser.tokenize(code2, lang2);

        double jScore = jaccard.calculate(tokens1, tokens2);
        double cScore = jaccard.calculate(tokens1, tokens2);
        double lScore = levenshtein.calculate(tokens1, tokens2); 

        ComparisonResult result = new ComparisonResult(
            file1.getName(), file2.getName(), jScore, cScore, lScore);

        // Save to H2 database
        DatabaseManager db = DatabaseManager.getInstance();
        db.saveSubmission(file1.getName(), lang1, code1);
        db.saveSubmission(file2.getName(), lang2, code2);
        db.saveComparison(file1.getName(), file2.getName(),
            jScore, cScore, lScore, result.overallScore, result.verdict);

        return result;
    }
}