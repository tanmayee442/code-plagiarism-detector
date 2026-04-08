package com.plagiarism.algorithm;

import java.util.*;

public class JaccardSimilarity {

    /**
     * Jaccard = |A ∩ B| / |A ∪ B|
     * Best for detecting token-set overlap (variable renames, reordering)
     */
    public double calculate(List<String> tokens1, List<String> tokens2) {
        Set<String> set1 = new HashSet<>(tokens1);
        Set<String> set2 = new HashSet<>(tokens2);

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        if (union.isEmpty()) return 0.0;
        return (double) intersection.size() / union.size();
    }
}