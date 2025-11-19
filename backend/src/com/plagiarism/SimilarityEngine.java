package com.plagiarism;

import java.util.*;

/**
 * Core engine for calculating similarity between two code files
 */
public class SimilarityEngine {
    
    /**
     * Calculate overall similarity percentage between two code files
     */
    public double calculateSimilarity(CodeFile file1, CodeFile file2) {
        // Use multiple metrics and average them
        double tokenSimilarity = calculateTokenSimilarity(file1, file2);
        double lineSimilarity = calculateLineSimilarity(file1, file2);
        double structureSimilarity = calculateStructureSimilarity(file1, file2);
        
        // Weighted average: tokens (40%), lines (40%), structure (20%)
        return (tokenSimilarity * 0.4) + (lineSimilarity * 0.4) + (structureSimilarity * 0.2);
    }
    
    /**
     * Calculate similarity based on token comparison
     */
    private double calculateTokenSimilarity(CodeFile file1, CodeFile file2) {
        List<String> tokens1 = file1.getTokens();
        List<String> tokens2 = file2.getTokens();
        
        if (tokens1.isEmpty() && tokens2.isEmpty()) {
            return 100.0;
        }
        
        if (tokens1.isEmpty() || tokens2.isEmpty()) {
            return 0.0;
        }
        
        // Find common tokens
        Set<String> set1 = new HashSet<>(tokens1);
        Set<String> set2 = new HashSet<>(tokens2);
        
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        
        // Jaccard similarity
        return (intersection.size() * 100.0) / union.size();
    }
    
    /**
     * Calculate similarity based on line-by-line comparison
     */
    private double calculateLineSimilarity(CodeFile file1, CodeFile file2) {
        int totalLines = Math.max(file1.getLineCount(), file2.getLineCount());
        if (totalLines == 0) {
            return 100.0;
        }
        
        int matchingLines = 0;
        int minLines = Math.min(file1.getLineCount(), file2.getLineCount());
        
        // Compare lines directly
        for (int i = 0; i < minLines; i++) {
            String line1 = file1.getNormalizedLine(i);
            String line2 = file2.getNormalizedLine(i);
            
            // Skip empty lines
            if (line1.isEmpty() && line2.isEmpty()) {
                continue;
            }
            
            // Check for exact match
            if (line1.equals(line2)) {
                matchingLines++;
            } else {
                // Check for partial match using Levenshtein distance
                double similarity = calculateLevenshteinSimilarity(line1, line2);
                if (similarity > 0.8) { // 80% similar
                    matchingLines++;
                }
            }
        }
        
        return (matchingLines * 100.0) / totalLines;
    }
    
    /**
     * Calculate structural similarity (based on length, token count, etc.)
     */
    private double calculateStructureSimilarity(CodeFile file1, CodeFile file2) {
        int lineCount1 = file1.getLineCount();
        int lineCount2 = file2.getLineCount();
        int tokenCount1 = file1.getTokenCount();
        int tokenCount2 = file2.getTokenCount();
        
        // Calculate similarity based on structure metrics
        double lineSimilarity = 1.0 - (Math.abs(lineCount1 - lineCount2) / (double) Math.max(lineCount1, lineCount2));
        double tokenSimilarity = 1.0 - (Math.abs(tokenCount1 - tokenCount2) / (double) Math.max(tokenCount1, tokenCount2));
        
        return ((lineSimilarity + tokenSimilarity) / 2.0) * 100.0;
    }
    
    /**
     * Find matching lines between two code files
     * Returns a map with line indices that match
     */
    public Map<String, List<Integer>> findMatchingLines(CodeFile file1, CodeFile file2) {
        Map<String, List<Integer>> result = new HashMap<>();
        List<Integer> matchingLines1 = new ArrayList<>();
        List<Integer> matchingLines2 = new ArrayList<>();
        
        // Create a map of normalized lines from file2 for quick lookup
        Map<String, List<Integer>> file2LineMap = new HashMap<>();
        for (int i = 0; i < file2.getLineCount(); i++) {
            String normalizedLine = file2.getNormalizedLine(i);
            if (!normalizedLine.isEmpty()) {
                file2LineMap.computeIfAbsent(normalizedLine, k -> new ArrayList<>()).add(i);
            }
        }
        
        // Find matches for each line in file1
        Set<Integer> usedFile2Lines = new HashSet<>();
        for (int i = 0; i < file1.getLineCount(); i++) {
            String line1 = file1.getNormalizedLine(i);
            
            if (line1.isEmpty()) {
                continue;
            }
            
            // Check for exact match
            if (file2LineMap.containsKey(line1)) {
                List<Integer> matchingIndices = file2LineMap.get(line1);
                for (int j : matchingIndices) {
                    if (!usedFile2Lines.contains(j)) {
                        matchingLines1.add(i);
                        matchingLines2.add(j);
                        usedFile2Lines.add(j);
                        break;
                    }
                }
            } else {
                // Check for similar lines using Levenshtein distance
                for (int j = 0; j < file2.getLineCount(); j++) {
                    if (usedFile2Lines.contains(j)) {
                        continue;
                    }
                    
                    String line2 = file2.getNormalizedLine(j);
                    if (line2.isEmpty()) {
                        continue;
                    }
                    
                    double similarity = calculateLevenshteinSimilarity(line1, line2);
                    if (similarity > 0.85) { // 85% similar
                        matchingLines1.add(i);
                        matchingLines2.add(j);
                        usedFile2Lines.add(j);
                        break;
                    }
                }
            }
        }
        
        result.put("code1", matchingLines1);
        result.put("code2", matchingLines2);
        return result;
    }
    
    /**
     * Calculate Levenshtein distance-based similarity between two strings
     * Returns a value between 0.0 (completely different) and 1.0 (identical)
     */
    private double calculateLevenshteinSimilarity(String s1, String s2) {
        int distance = levenshteinDistance(s1, s2);
        int maxLength = Math.max(s1.length(), s2.length());
        
        if (maxLength == 0) {
            return 1.0;
        }
        
        return 1.0 - ((double) distance / maxLength);
    }
    
    /**
     * Calculate Levenshtein distance between two strings
     */
    private int levenshteinDistance(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();
        
        int[][] dp = new int[len1 + 1][len2 + 1];
        
        for (int i = 0; i <= len1; i++) {
            dp[i][0] = i;
        }
        
        for (int j = 0; j <= len2; j++) {
            dp[0][j] = j;
        }
        
        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }
        
        return dp[len1][len2];
    }
}
