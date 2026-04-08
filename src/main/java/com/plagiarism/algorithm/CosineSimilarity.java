package com.plagiarism.algorithm;

import java.util.*;

public class CosineSimilarity {

    /**
     * Cosine similarity on TF-IDF vectors
     * Best for detecting structural similarity even when token frequency differs
     */
    public double calculate(List<String> tokens1, List<String> tokens2) {
        Map<String, Double> vec1 = buildTfIdf(tokens1, tokens2);
        Map<String, Double> vec2 = buildTfIdf(tokens2, tokens1);

        double dotProduct = 0, mag1 = 0, mag2 = 0;
        Set<String> allTerms = new HashSet<>(vec1.keySet());
        allTerms.addAll(vec2.keySet());

        for (String term : allTerms) {
            double v1 = vec1.getOrDefault(term, 0.0);
            double v2 = vec2.getOrDefault(term, 0.0);
            dotProduct += v1 * v2;
            mag1 += v1 * v1;
            mag2 += v2 * v2;
        }

        double magnitude = Math.sqrt(mag1) * Math.sqrt(mag2);
        return magnitude == 0 ? 0.0 : dotProduct / magnitude;
    }

    private Map<String, Double> buildTfIdf(List<String> doc, List<String> otherDoc) {
        Map<String, Integer> freq = new HashMap<>();
        for (String t : doc) freq.merge(t, 1, Integer::sum);

        Set<String> otherSet = new HashSet<>(otherDoc);
        Map<String, Double> tfidf = new HashMap<>();
        int total = doc.size();

        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            double tf = (double) e.getValue() / total;
            // IDF: term in both docs = lower score, unique = higher score
            double idf = otherSet.contains(e.getKey()) ? 1.0 : 2.0;
            tfidf.put(e.getKey(), tf * idf);
        }
        return tfidf;
    }
}