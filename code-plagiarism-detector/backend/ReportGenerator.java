import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

/**
 * Generates reports from similarity results
 */
public class ReportGenerator {
    private CodeComparator comparator;

    public ReportGenerator() {
        this.comparator = new CodeComparator();
    }

    /**
     * Generate a comprehensive JSON report
     */
    public String generateJSONReport(SimilarityEngine.SimilarityResult result) {
        JSONObject report = new JSONObject();

        // Overall metrics
        report.put("overallSimilarity", Math.round(result.overallSimilarity * 10000.0) / 100.0);
        report.put("lineSimilarity", Math.round(result.lineSimilarity * 10000.0) / 100.0);
        report.put("tokenSimilarity", Math.round(result.tokenSimilarity * 10000.0) / 100.0);
        report.put("structuralSimilarity", Math.round(result.structuralSimilarity * 10000.0) / 100.0);

        // Statistics
        JSONObject stats = new JSONObject();
        stats.put("file1TotalLines", result.file1TotalLines);
        stats.put("file2TotalLines", result.file2TotalLines);
        stats.put("matchingLines", result.totalMatchingLines);
        report.put("statistics", stats);

        // Verdict
        report.put("verdict", comparator.getVerdict(result.overallSimilarity));
        report.put("color", comparator.getSimilarityColor(result.overallSimilarity));

        // Matching lines
        JSONArray matches = new JSONArray();
        for (SimilarityEngine.LineMatch match : result.matchingLines) {
            JSONObject matchObj = new JSONObject();
            matchObj.put("file1Line", match.file1LineNumber);
            matchObj.put("file2Line", match.file2LineNumber);
            matchObj.put("content", match.content);
            matchObj.put("confidence", Math.round(match.confidence * 100.0) / 100.0);
            matches.put(matchObj);
        }
        report.put("matches", matches);

        // Timestamp
        report.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));

        return report.toString();
    }

    /**
     * Generate a text-based report (for console output)
     */
    public String generateTextReport(SimilarityEngine.SimilarityResult result) {
        StringBuilder report = new StringBuilder();

        report.append("=".repeat(60)).append("\n");
        report.append("CODE PLAGIARISM DETECTION REPORT\n");
        report.append("=".repeat(60)).append("\n\n");

        report.append("SIMILARITY METRICS:\n");
        report.append(String.format("  Overall Similarity:    %.2f%%\n", result.overallSimilarity * 100));
        report.append(String.format("  Line Similarity:       %.2f%%\n", result.lineSimilarity * 100));
        report.append(String.format("  Token Similarity:      %.2f%%\n", result.tokenSimilarity * 100));
        report.append(String.format("  Structural Similarity: %.2f%%\n\n", result.structuralSimilarity * 100));

        report.append("STATISTICS:\n");
        report.append(String.format("  File 1 Total Lines: %d\n", result.file1TotalLines));
        report.append(String.format("  File 2 Total Lines: %d\n", result.file2TotalLines));
        report.append(String.format("  Matching Lines:     %d\n\n", result.totalMatchingLines));

        report.append("VERDICT: ").append(comparator.getVerdict(result.overallSimilarity)).append("\n\n");

        if (!result.matchingLines.isEmpty()) {
            report.append("MATCHING LINES (Top 10):\n");
            int count = 0;
            for (SimilarityEngine.LineMatch match : result.matchingLines) {
                if (count >= 10) break;
                report.append(String.format("  [%d <-> %d] %.0f%% match: %s\n",
                    match.file1LineNumber + 1,
                    match.file2LineNumber + 1,
                    match.confidence * 100,
                    match.content.trim()));
                count++;
            }
        }

        report.append("\n").append("=".repeat(60)).append("\n");

        return report.toString();
    }

    /**
     * Generate a summary string
     */
    public String generateSummary(SimilarityEngine.SimilarityResult result) {
        return String.format(
            "Similarity: %.2f%% | Matches: %d/%d lines | Verdict: %s",
            result.overallSimilarity * 100,
            result.totalMatchingLines,
            Math.max(result.file1TotalLines, result.file2TotalLines),
            comparator.getVerdict(result.overallSimilarity)
        );
    }
}
