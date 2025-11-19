package com.plagiarism;

import java.util.*;

/**
 * Orchestrates the comparison process between two code files
 */
public class CodeComparator {
    private CodeFile file1;
    private CodeFile file2;
    private SimilarityEngine engine;
    private double similarityScore;
    private Map<String, List<Integer>> matchingLines;
    
    public CodeComparator() {
        this.engine = new SimilarityEngine();
    }
    
    /**
     * Compare two code strings
     */
    public void compare(String code1, String code2) {
        // Create CodeFile objects
        this.file1 = new CodeFile(code1);
        this.file2 = new CodeFile(code2);
        
        // Calculate similarity
        this.similarityScore = engine.calculateSimilarity(file1, file2);
        
        // Find matching lines
        this.matchingLines = engine.findMatchingLines(file1, file2);
    }
    
    /**
     * Get the similarity score (0-100)
     */
    public double getSimilarityScore() {
        return similarityScore;
    }
    
    /**
     * Get matching lines for both files
     */
    public Map<String, List<Integer>> getMatchingLines() {
        return matchingLines;
    }
    
    /**
     * Get the first code file
     */
    public CodeFile getFile1() {
        return file1;
    }
    
    /**
     * Get the second code file
     */
    public CodeFile getFile2() {
        return file2;
    }
    
    /**
     * Get the number of matching lines
     */
    public int getMatchCount() {
        if (matchingLines == null) {
            return 0;
        }
        return matchingLines.get("code1").size();
    }
    
    /**
     * Get total lines in file 1
     */
    public int getTotalLines1() {
        return file1 != null ? file1.getLineCount() : 0;
    }
    
    /**
     * Get total lines in file 2
     */
    public int getTotalLines2() {
        return file2 != null ? file2.getLineCount() : 0;
    }
}
