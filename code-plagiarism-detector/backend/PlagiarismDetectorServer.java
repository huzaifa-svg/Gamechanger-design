import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import org.json.*;

/**
 * HTTP Server for the Plagiarism Detector
 */
public class PlagiarismDetectorServer {
    private HttpServer server;
    private CodeComparator comparator;
    private ReportGenerator reportGenerator;
    private static final int PORT = 8080;

    public PlagiarismDetectorServer() {
        this.comparator = new CodeComparator();
        this.reportGenerator = new ReportGenerator();
    }

    /**
     * Start the HTTP server
     */
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // API endpoint for code comparison
        server.createContext("/api/compare", this::handleCompare);

        // Static file serving for frontend
        server.createContext("/", this::handleStaticFiles);

        server.setExecutor(null);
        server.start();

        System.out.println("=".repeat(60));
        System.out.println("Code Plagiarism Detector Server Started");
        System.out.println("=".repeat(60));
        System.out.println("Server running at: http://localhost:" + PORT);
        System.out.println("API Endpoint: http://localhost:" + PORT + "/api/compare");
        System.out.println("Press Ctrl+C to stop the server");
        System.out.println("=".repeat(60));
    }

    /**
     * Handle code comparison requests
     */
    private void handleCompare(HttpExchange exchange) throws IOException {
        // Enable CORS
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"POST".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            return;
        }

        try {
            // Read request body
            String requestBody = new BufferedReader(
                new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));

            // Parse JSON
            JSONObject json = new JSONObject(requestBody);
            String code1 = json.getString("code1");
            String code2 = json.getString("code2");
            String fileName1 = json.optString("fileName1", "Student 1");
            String fileName2 = json.optString("fileName2", "Student 2");

            // Validate input
            if (code1 == null || code1.trim().isEmpty() ||
                code2 == null || code2.trim().isEmpty()) {
                sendResponse(exchange, 400, "{\"error\": \"Both code snippets are required\"}");
                return;
            }

            // Perform comparison
            SimilarityEngine.SimilarityResult result = comparator.compareCode(
                code1, code2, fileName1, fileName2
            );

            // Generate report
            String jsonReport = reportGenerator.generateJSONReport(result);

            // Log to console
            System.out.println("\n" + reportGenerator.generateTextReport(result));

            // Send response
            sendResponse(exchange, 200, jsonReport);

        } catch (Exception e) {
            e.printStackTrace();
            String errorJson = String.format("{\"error\": \"Server error: %s\"}",
                e.getMessage().replace("\"", "\\\""));
            sendResponse(exchange, 500, errorJson);
        }
    }

    /**
     * Serve static files (HTML, CSS, JS)
     */
    private void handleStaticFiles(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        if (path.equals("/")) {
            path = "/index.html";
        }

        // Map to frontend directory
        String filePath = "../frontend" + path;
        File file = new File(filePath);

        if (!file.exists() || file.isDirectory()) {
            sendResponse(exchange, 404, "404 - File Not Found");
            return;
        }

        // Determine content type
        String contentType = "text/plain";
        if (path.endsWith(".html")) contentType = "text/html";
        else if (path.endsWith(".css")) contentType = "text/css";
        else if (path.endsWith(".js")) contentType = "application/javascript";
        else if (path.endsWith(".json")) contentType = "application/json";

        // Read and send file
        byte[] fileContent = java.nio.file.Files.readAllBytes(file.toPath());

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, fileContent.length);

        OutputStream os = exchange.getResponseBody();
        os.write(fileContent);
        os.close();
    }

    /**
     * Send HTTP response
     */
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);

        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    /**
     * Stop the server
     */
    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("Server stopped");
        }
    }

    /**
     * Main method to run the server
     */
    public static void main(String[] args) {
        try {
            PlagiarismDetectorServer server = new PlagiarismDetectorServer();
            server.start();

            // Keep the server running
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
