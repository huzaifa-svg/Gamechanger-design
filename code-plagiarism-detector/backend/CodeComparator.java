/**
 * Facade class to coordinate the comparison process
 */
public class CodeComparator {
    private SimilarityEngine engine;

    public CodeComparator() {
        this.engine = new SimilarityEngine();
    }

    /**
     * Compare two code snippets and return similarity result
     */
    public SimilarityEngine.SimilarityResult compareCode(String code1, String code2) {
        return compareCode(code1, code2, "File1", "File2");
    }

    /**
     * Compare two code snippets with file names
     */
    public SimilarityEngine.SimilarityResult compareCode(
            String code1, String code2, String fileName1, String fileName2) {

        // Create CodeFile objects
        CodeFile file1 = new CodeFile(fileName1, code1);
        CodeFile file2 = new CodeFile(fileName2, code2);

        // Calculate similarity using the engine
        return engine.calculateSimilarity(file1, file2);
    }

    /**
     * Get a verdict based on similarity percentage
     */
    public String getVerdict(double similarity) {
        if (similarity >= 0.9) {
            return "EXTREMELY HIGH - Very likely plagiarized";
        } else if (similarity >= 0.75) {
            return "HIGH - Suspicious similarity detected";
        } else if (similarity >= 0.5) {
            return "MODERATE - Some similarities found";
        } else if (similarity >= 0.25) {
            return "LOW - Minor similarities";
        } else {
            return "VERY LOW - Codes are different";
        }
    }

    /**
     * Get color code for similarity level
     */
    public String getSimilarityColor(double similarity) {
        if (similarity >= 0.9) {
            return "#dc3545"; // Red
        } else if (similarity >= 0.75) {
            return "#fd7e14"; // Orange
        } else if (similarity >= 0.5) {
            return "#ffc107"; // Yellow
        } else if (similarity >= 0.25) {
            return "#20c997"; // Teal
        } else {
            return "#28a745"; // Green
        }
    }
}
