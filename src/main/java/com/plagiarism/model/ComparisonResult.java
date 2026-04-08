package com.plagiarism.model;

public class ComparisonResult {
    public final String file1, file2;
    public final double jaccardScore, cosineScore, levenshteinScore, overallScore;
    public final String verdict;

    public ComparisonResult(String file1, String file2,
                            double jaccard, double cosine, double levenshtein) {
        this.file1 = file1;
        this.file2 = file2;
        this.jaccardScore = jaccard;
        this.cosineScore = cosine;
        this.levenshteinScore = levenshtein;
        this.overallScore = (jaccard * 0.4) + (cosine * 0.4) + (levenshtein * 0.2);
        this.verdict = overallScore >= 0.8 ? "HIGH PLAGIARISM"
                     : overallScore >= 0.5 ? "MODERATE SIMILARITY"
                     : "LOW SIMILARITY";
    }

    @Override
    public String toString() {
        return String.format(
            "Jaccard: %.1f%%  |  Cosine: %.1f%%  |  Edit: %.1f%%  |  Overall: %.1f%%  →  %s",
            jaccardScore * 100, cosineScore * 100,
            levenshteinScore * 100, overallScore * 100, verdict);
    }
}
