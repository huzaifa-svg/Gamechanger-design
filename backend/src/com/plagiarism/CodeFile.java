package com.plagiarism;

import java.util.*;

/**
 * Represents a code file with its content and provides methods for analysis
 */
public class CodeFile {
    private String content;
    private List<String> lines;
    private List<String> tokens;
    private String normalizedContent;
    
    public CodeFile(String content) {
        this.content = content;
        this.lines = new ArrayList<>();
        this.tokens = new ArrayList<>();
        processContent();
    }
    
    /**
     * Process the content: split into lines, tokenize, and normalize
     */
    private void processContent() {
        // Split content into lines
        String[] lineArray = content.split("\n");
        for (String line : lineArray) {
            lines.add(line);
        }
        
        // Tokenize the content
        tokenize();
        
        // Normalize content (remove extra whitespace, convert to lowercase)
        normalizedContent = content.replaceAll("\\s+", " ").toLowerCase().trim();
    }
    
    /**
     * Tokenize the content into meaningful tokens
     */
    private void tokenize() {
        // Split by whitespace and common delimiters
        String[] tokenArray = content.split("[\\s\\{\\}\\(\\)\\[\\];,\\.]+");
        for (String token : tokenArray) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                tokens.add(trimmed.toLowerCase());
            }
        }
    }
    
    /**
     * Get the original content
     */
    public String getContent() {
        return content;
    }
    
    /**
     * Get all lines
     */
    public List<String> getLines() {
        return lines;
    }
    
    /**
     * Get a specific line by index (0-based)
     */
    public String getLine(int index) {
        if (index >= 0 && index < lines.size()) {
            return lines.get(index);
        }
        return "";
    }
    
    /**
     * Get normalized line (trimmed and lowercase)
     */
    public String getNormalizedLine(int index) {
        if (index >= 0 && index < lines.size()) {
            return lines.get(index).trim().toLowerCase();
        }
        return "";
    }
    
    /**
     * Get all tokens
     */
    public List<String> getTokens() {
        return tokens;
    }
    
    /**
     * Get normalized content
     */
    public String getNormalizedContent() {
        return normalizedContent;
    }
    
    /**
     * Get total number of lines
     */
    public int getLineCount() {
        return lines.size();
    }
    
    /**
     * Get total number of tokens
     */
    public int getTokenCount() {
        return tokens.size();
    }
    
    /**
     * Check if a line is empty or contains only whitespace
     */
    public boolean isEmptyLine(int index) {
        if (index >= 0 && index < lines.size()) {
            return lines.get(index).trim().isEmpty();
        }
        return true;
    }
    
    /**
     * Get hash code for the normalized content
     */
    public int getContentHash() {
        return normalizedContent.hashCode();
    }
}
