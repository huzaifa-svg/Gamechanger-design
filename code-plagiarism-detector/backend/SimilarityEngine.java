import java.util.*;

/**
 * Engine to calculate similarity between two code files
 */
public class SimilarityEngine {

    /**
     * Represents a match between two lines
     */
    public static class LineMatch {
        public int file1LineNumber;
        public int file2LineNumber;
        public String content;
        public double confidence;

        public LineMatch(int line1, int line2, String content, double confidence) {
            this.file1LineNumber = line1;
            this.file2LineNumber = line2;
            this.content = content;
            this.confidence = confidence;
        }
    }

    /**
     * Similarity result containing all metrics
     */
    public static class SimilarityResult {
        public double overallSimilarity;
        public double lineSimilarity;
        public double tokenSimilarity;
        public double structuralSimilarity;
        public List<LineMatch> matchingLines;
        public int totalMatchingLines;
        public int file1TotalLines;
        public int file2TotalLines;

        public SimilarityResult() {
            this.matchingLines = new ArrayList<>();
        }
    }

    /**
     * Calculate comprehensive similarity between two code files
     */
    public SimilarityResult calculateSimilarity(CodeFile file1, CodeFile file2) {
        SimilarityResult result = new SimilarityResult();

        result.file1TotalLines = file1.getTotalLines();
        result.file2TotalLines = file2.getTotalLines();

        // Calculate line-by-line similarity
        result.lineSimilarity = calculateLineSimilarity(file1, file2, result);

        // Calculate token-based similarity
        result.tokenSimilarity = calculateTokenSimilarity(file1, file2);

        // Calculate structural similarity
        result.structuralSimilarity = calculateStructuralSimilarity(file1, file2);

        // Calculate overall similarity (weighted average)
        result.overallSimilarity = (result.lineSimilarity * 0.5) +
                                    (result.tokenSimilarity * 0.3) +
                                    (result.structuralSimilarity * 0.2);

        return result;
    }

    /**
     * Calculate line-by-line similarity with matching detection
     */
    private double calculateLineSimilarity(CodeFile file1, CodeFile file2, SimilarityResult result) {
        List<String> normalized1 = file1.getNormalizedLines();
        List<String> normalized2 = file2.getNormalizedLines();

        Set<Integer> matchedInFile2 = new HashSet<>();
        int matchCount = 0;

        // Compare each line from file1 with lines in file2
        for (int i = 0; i < normalized1.size(); i++) {
            String line1 = normalized1.get(i);

            // Skip empty lines
            if (line1.isEmpty()) continue;

            for (int j = 0; j < normalized2.size(); j++) {
                String line2 = normalized2.get(j);

                // Skip empty lines and already matched lines
                if (line2.isEmpty() || matchedInFile2.contains(j)) continue;

                // Check for exact match
                if (line1.equals(line2)) {
                    matchCount++;
                    matchedInFile2.add(j);
                    result.matchingLines.add(new LineMatch(
                        i, j, file1.getLine(i), 1.0
                    ));
                    break;
                }
                // Check for fuzzy match (similarity > 80%)
                else {
                    double similarity = calculateStringSimilarity(line1, line2);
                    if (similarity > 0.8) {
                        matchCount++;
                        matchedInFile2.add(j);
                        result.matchingLines.add(new LineMatch(
                            i, j, file1.getLine(i), similarity
                        ));
                        break;
                    }
                }
            }
        }

        result.totalMatchingLines = matchCount;

        // Calculate similarity percentage
        int totalNonEmptyLines = Math.max(
            countNonEmptyLines(normalized1),
            countNonEmptyLines(normalized2)
        );

        return totalNonEmptyLines > 0 ? (double) matchCount / totalNonEmptyLines : 0.0;
    }

    /**
     * Calculate token-based similarity (Jaccard similarity)
     */
    private double calculateTokenSimilarity(CodeFile file1, CodeFile file2) {
        List<String> tokens1 = file1.getTokens();
        List<String> tokens2 = file2.getTokens();

        Set<String> set1 = new HashSet<>(tokens1);
        Set<String> set2 = new HashSet<>(tokens2);

        // Calculate intersection
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        // Calculate union
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.size() > 0 ? (double) intersection.size() / union.size() : 0.0;
    }

    /**
     * Calculate structural similarity based on code patterns
     */
    private double calculateStructuralSimilarity(CodeFile file1, CodeFile file2) {
        String structure1 = extractStructure(file1);
        String structure2 = extractStructure(file2);

        return calculateStringSimilarity(structure1, structure2);
    }

    /**
     * Extract structural pattern from code (brackets, braces, etc.)
     */
    private String extractStructure(CodeFile file) {
        StringBuilder structure = new StringBuilder();
        for (String line : file.getLines()) {
            for (char c : line.toCharArray()) {
                if (c == '{' || c == '}' || c == '(' || c == ')' ||
                    c == '[' || c == ']' || c == ';') {
                    structure.append(c);
                }
            }
        }
        return structure.toString();
    }

    /**
     * Calculate string similarity using Levenshtein distance
     */
    private double calculateStringSimilarity(String s1, String s2) {
        if (s1.equals(s2)) return 1.0;
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;

        int maxLen = Math.max(s1.length(), s2.length());
        int distance = levenshteinDistance(s1, s2);

        return 1.0 - ((double) distance / maxLen);
    }

    /**
     * Calculate Levenshtein distance between two strings
     */
    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[s1.length()][s2.length()];
    }

    /**
     * Count non-empty lines
     */
    private int countNonEmptyLines(List<String> lines) {
        int count = 0;
        for (String line : lines) {
            if (!line.isEmpty()) {
                count++;
            }
        }
        return count;
    }
}
