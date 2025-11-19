/**
 * Test class to verify the plagiarism detector works correctly
 */
public class TestPlagiarismDetector {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Testing Plagiarism Detector");
        System.out.println("========================================\n");

        // Test 1: Identical code
        System.out.println("TEST 1: Identical Code");
        testIdenticalCode();

        // Test 2: Similar code with renamed variables
        System.out.println("\nTEST 2: Similar Code (Renamed Variables)");
        testSimilarCode();

        // Test 3: Completely different code
        System.out.println("\nTEST 3: Completely Different Code");
        testDifferentCode();

        System.out.println("\n========================================");
        System.out.println("  All Tests Completed!");
        System.out.println("========================================");
    }

    private static void testIdenticalCode() {
        String code1 = "public class Test {\n" +
                       "    public static void main(String[] args) {\n" +
                       "        System.out.println(\"Hello\");\n" +
                       "    }\n" +
                       "}";

        String code2 = code1; // Identical

        CodeComparator comparator = new CodeComparator();
        SimilarityEngine.SimilarityResult result = comparator.compareCode(code1, code2);

        System.out.println("Expected: ~100% similarity");
        System.out.println("Actual: " + String.format("%.1f%%", result.overallSimilarity * 100));
        System.out.println("Verdict: " + comparator.getVerdict(result.overallSimilarity));
        System.out.println("Status: " + (result.overallSimilarity > 0.95 ? "[PASS]" : "[FAIL]"));
    }

    private static void testSimilarCode() {
        String code1 = "public class BubbleSort {\n" +
                       "    public static void sort(int[] arr) {\n" +
                       "        for (int i = 0; i < arr.length; i++) {\n" +
                       "            for (int j = 0; j < arr.length - 1; j++) {\n" +
                       "                if (arr[j] > arr[j + 1]) {\n" +
                       "                    int temp = arr[j];\n" +
                       "                    arr[j] = arr[j + 1];\n" +
                       "                    arr[j + 1] = temp;\n" +
                       "                }\n" +
                       "            }\n" +
                       "        }\n" +
                       "    }\n" +
                       "}";

        String code2 = "public class SortAlgorithm {\n" +
                       "    public static void bubbleSort(int[] array) {\n" +
                       "        for (int x = 0; x < array.length; x++) {\n" +
                       "            for (int y = 0; y < array.length - 1; y++) {\n" +
                       "                if (array[y] > array[y + 1]) {\n" +
                       "                    int temporary = array[y];\n" +
                       "                    array[y] = array[y + 1];\n" +
                       "                    array[y + 1] = temporary;\n" +
                       "                }\n" +
                       "            }\n" +
                       "        }\n" +
                       "    }\n" +
                       "}";

        CodeComparator comparator = new CodeComparator();
        SimilarityEngine.SimilarityResult result = comparator.compareCode(code1, code2);

        System.out.println("Expected: 70-90% similarity");
        System.out.println("Actual: " + String.format("%.1f%%", result.overallSimilarity * 100));
        System.out.println("Verdict: " + comparator.getVerdict(result.overallSimilarity));
        System.out.println("Status: " + (result.overallSimilarity > 0.60 && result.overallSimilarity < 0.95 ? "✓ PASS" : "✗ FAIL"));
    }

    private static void testDifferentCode() {
        String code1 = "public class Calculator {\n" +
                       "    public int add(int a, int b) {\n" +
                       "        return a + b;\n" +
                       "    }\n" +
                       "}";

        String code2 = "public class StringUtils {\n" +
                       "    public String reverse(String text) {\n" +
                       "        StringBuilder sb = new StringBuilder(text);\n" +
                       "        return sb.reverse().toString();\n" +
                       "    }\n" +
                       "}";

        CodeComparator comparator = new CodeComparator();
        SimilarityEngine.SimilarityResult result = comparator.compareCode(code1, code2);

        System.out.println("Expected: <30% similarity");
        System.out.println("Actual: " + String.format("%.1f%%", result.overallSimilarity * 100));
        System.out.println("Verdict: " + comparator.getVerdict(result.overallSimilarity));
        System.out.println("Status: " + (result.overallSimilarity < 0.40 ? "✓ PASS" : "✗ FAIL"));
    }
}
