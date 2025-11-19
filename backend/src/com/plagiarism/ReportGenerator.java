package com.plagiarism;

import java.util.*;

/**
 * Generates comparison reports in JSON format
 */
public class ReportGenerator {
    private CodeComparator comparator;
    
    public ReportGenerator(CodeComparator comparator) {
        this.comparator = comparator;
    }
    
    /**
     * Generate a complete report as JSON string
     */
    public String generateReport() {
        StringBuilder json = new StringBuilder();
        json.append("{");
        
        // Similarity score
        json.append("\"similarity\":");
        json.append(String.format("%.2f", comparator.getSimilarityScore()));
        json.append(",");
        
        // Matching lines
        json.append("\"matchingLines\":{");
        Map<String, List<Integer>> matchingLines = comparator.getMatchingLines();
        
        json.append("\"code1\":");
        json.append(listToJson(matchingLines.get("code1")));
        json.append(",");
        
        json.append("\"code2\":");
        json.append(listToJson(matchingLines.get("code2")));
        json.append("},");
        
        // Total lines
        json.append("\"totalLines1\":");
        json.append(comparator.getTotalLines1());
        json.append(",");
        
        json.append("\"totalLines2\":");
        json.append(comparator.getTotalLines2());
        json.append(",");
        
        // Match count
        json.append("\"matchCount\":");
        json.append(comparator.getMatchCount());
        
        json.append("}");
        
        return json.toString();
    }
    
    /**
     * Convert a list of integers to JSON array string
     */
    private String listToJson(List<Integer> list) {
        StringBuilder json = new StringBuilder();
        json.append("[");
        
        for (int i = 0; i < list.size(); i++) {
            json.append(list.get(i));
            if (i < list.size() - 1) {
                json.append(",");
            }
        }
        
        json.append("]");
        return json.toString();
    }
    
    /**
     * Generate a summary report
     */
    public String generateSummary() {
        double similarity = comparator.getSimilarityScore();
        int matchCount = comparator.getMatchCount();
        int totalLines1 = comparator.getTotalLines1();
        int totalLines2 = comparator.getTotalLines2();
        
        StringBuilder summary = new StringBuilder();
        summary.append("Plagiarism Detection Report\n");
        summary.append("===========================\n");
        summary.append(String.format("Similarity Score: %.2f%%\n", similarity));
        summary.append(String.format("Matching Lines: %d\n", matchCount));
        summary.append(String.format("Total Lines (Code 1): %d\n", totalLines1));
        summary.append(String.format("Total Lines (Code 2): %d\n", totalLines2));
        
        if (similarity >= 80) {
            summary.append("\nVerdict: HIGH SIMILARITY - Possible plagiarism detected!\n");
        } else if (similarity >= 50) {
            summary.append("\nVerdict: MODERATE SIMILARITY - Further investigation recommended.\n");
        } else {
            summary.append("\nVerdict: LOW SIMILARITY - Codes appear to be original.\n");
        }
        
        return summary.toString();
    }
}
