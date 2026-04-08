package com.plagiarism.algorithm;

import java.util.List;

public class LevenshteinDistance {

    /**
     * Normalized Levenshtein on token sequences.
     * Best for detecting copy-paste with minor insertions/deletions.
     * Returns similarity (1 - normalized distance).
     */
    public double calculate(List<String> tokens1, List<String> tokens2) {
        // Use first 200 tokens to keep it fast
        List<String> t1 = tokens1.subList(0, Math.min(tokens1.size(), 200));
        List<String> t2 = tokens2.subList(0, Math.min(tokens2.size(), 200));

        int m = t1.size(), n = t2.size();
        if (m == 0 && n == 0) return 1.0;
        if (m == 0 || n == 0) return 0.0;

        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (t1.get(i-1).equals(t2.get(j-1))) {
                    dp[i][j] = dp[i-1][j-1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i-1][j-1],
                               Math.min(dp[i-1][j], dp[i][j-1]));
                }
            }
        }

        double maxLen = Math.max(m, n);
        return 1.0 - (dp[m][n] / maxLen);
    }
}