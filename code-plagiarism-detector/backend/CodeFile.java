import java.util.*;

/**
 * Represents a code file with its content and analysis methods
 */
public class CodeFile {
    private String fileName;
    private String content;
    private List<String> lines;
    private List<String> normalizedLines;
    private int totalLines;

    public CodeFile(String fileName, String content) {
        this.fileName = fileName;
        this.content = content;
        this.lines = new ArrayList<>();
        this.normalizedLines = new ArrayList<>();
        processContent();
    }

    /**
     * Process the content and split into lines
     */
    private void processContent() {
        if (content == null || content.isEmpty()) {
            this.totalLines = 0;
            return;
        }

        String[] splitLines = content.split("\\r?\\n");
        for (String line : splitLines) {
            lines.add(line);
            normalizedLines.add(normalizeLine(line));
        }
        this.totalLines = lines.size();
    }

    /**
     * Normalize a line by removing whitespace and converting to lowercase
     */
    private String normalizeLine(String line) {
        // Remove all whitespace and convert to lowercase for comparison
        return line.replaceAll("\\s+", "").toLowerCase();
    }

    /**
     * Get original line at index
     */
    public String getLine(int index) {
        if (index >= 0 && index < lines.size()) {
            return lines.get(index);
        }
        return "";
    }

    /**
     * Get normalized line at index
     */
    public String getNormalizedLine(int index) {
        if (index >= 0 && index < normalizedLines.size()) {
            return normalizedLines.get(index);
        }
        return "";
    }

    // Getters
    public String getFileName() {
        return fileName;
    }

    public String getContent() {
        return content;
    }

    public List<String> getLines() {
        return new ArrayList<>(lines);
    }

    public List<String> getNormalizedLines() {
        return new ArrayList<>(normalizedLines);
    }

    public int getTotalLines() {
        return totalLines;
    }

    /**
     * Get tokens from the code (for advanced similarity)
     */
    public List<String> getTokens() {
        List<String> tokens = new ArrayList<>();
        for (String line : normalizedLines) {
            if (!line.isEmpty()) {
                // Split by common delimiters
                String[] lineTokens = line.split("[\\(\\)\\{\\}\\[\\];,\\.\\+\\-\\*\\/=<>!&|]");
                for (String token : lineTokens) {
                    if (!token.isEmpty()) {
                        tokens.add(token);
                    }
                }
            }
        }
        return tokens;
    }
}
