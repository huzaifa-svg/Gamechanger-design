package com.plagiarism;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * Simple HTTP server to handle plagiarism detection requests
 */
public class PlagiarismServer {
    private static final int PORT = 8080;
    private HttpServer server;
    
    public PlagiarismServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);
        setupRoutes();
        server.setExecutor(null); // Use default executor
    }
    
    /**
     * Setup API routes
     */
    private void setupRoutes() {
        // API endpoint for code comparison
        server.createContext("/api/compare", new CompareHandler());
        
        // Health check endpoint
        server.createContext("/api/health", new HealthHandler());
    }
    
    /**
     * Start the server
     */
    public void start() {
        server.start();
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   Code Plagiarism Detector Server                     ║");
        System.out.println("║   Server started on http://localhost:" + PORT + "            ║");
        System.out.println("║   API Endpoint: POST /api/compare                      ║");
        System.out.println("║   Press Ctrl+C to stop the server                      ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
    }
    
    /**
     * Handler for /api/compare endpoint
     */
    static class CompareHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Enable CORS
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            
            // Handle OPTIONS request (CORS preflight)
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(200, -1);
                return;
            }
            
            // Only accept POST requests
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                String response = "{\"error\":\"Method not allowed. Use POST.\"}";
                sendResponse(exchange, 405, response);
                return;
            }
            
            try {
                // Read request body
                String requestBody = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));
                
                // Parse JSON manually (simple parsing without external libraries)
                String code1 = extractJsonValue(requestBody, "code1");
                String code2 = extractJsonValue(requestBody, "code2");
                
                if (code1 == null || code2 == null) {
                    String response = "{\"error\":\"Missing code1 or code2 in request body\"}";
                    sendResponse(exchange, 400, response);
                    return;
                }
                
                // Perform comparison
                CodeComparator comparator = new CodeComparator();
                comparator.compare(code1, code2);
                
                // Generate report
                ReportGenerator reportGenerator = new ReportGenerator(comparator);
                String jsonReport = reportGenerator.generateReport();
                
                // Send response
                sendResponse(exchange, 200, jsonReport);
                
                // Log the comparison
                System.out.println("Comparison completed: Similarity = " + 
                    String.format("%.2f%%", comparator.getSimilarityScore()));
                
            } catch (Exception e) {
                String response = "{\"error\":\"Internal server error: " + 
                    escapeJson(e.getMessage()) + "\"}";
                sendResponse(exchange, 500, response);
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Handler for /api/health endpoint
     */
    static class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            
            String response = "{\"status\":\"ok\",\"message\":\"Server is running\"}";
            sendResponse(exchange, 200, response);
        }
    }
    
    /**
     * Send HTTP response
     */
    private static void sendResponse(HttpExchange exchange, int statusCode, String response) 
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
    
    /**
     * Extract value from JSON string (simple parser)
     */
    private static String extractJsonValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\"";
            int keyIndex = json.indexOf(searchKey);
            if (keyIndex == -1) {
                return null;
            }
            
            int colonIndex = json.indexOf(":", keyIndex);
            if (colonIndex == -1) {
                return null;
            }
            
            // Skip whitespace after colon
            int startIndex = colonIndex + 1;
            while (startIndex < json.length() && 
                   Character.isWhitespace(json.charAt(startIndex))) {
                startIndex++;
            }
            
            // Check if value is a string (starts with quote)
            if (startIndex < json.length() && json.charAt(startIndex) == '"') {
                startIndex++; // Skip opening quote
                StringBuilder value = new StringBuilder();
                boolean escaped = false;
                
                for (int i = startIndex; i < json.length(); i++) {
                    char c = json.charAt(i);
                    
                    if (escaped) {
                        // Handle escaped characters
                        switch (c) {
                            case 'n': value.append('\n'); break;
                            case 't': value.append('\t'); break;
                            case 'r': value.append('\r'); break;
                            case '\\': value.append('\\'); break;
                            case '"': value.append('"'); break;
                            default: value.append(c);
                        }
                        escaped = false;
                    } else if (c == '\\') {
                        escaped = true;
                    } else if (c == '"') {
                        // End of string value
                        return value.toString();
                    } else {
                        value.append(c);
                    }
                }
            }
            
            return null;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Escape special characters for JSON
     */
    private static String escapeJson(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    /**
     * Main method to start the server
     */
    public static void main(String[] args) {
        try {
            PlagiarismServer server = new PlagiarismServer();
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
