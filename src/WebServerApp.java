import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WebServerApp {

    private static final int PORT = 8080;
    private static final Path WEB_ROOT = Paths.get("web").toAbsolutePath().normalize();
    private static final Pattern JSON_STRING = Pattern.compile("\\\"%s\\\"\\s*:\\s*\\\"(.*?)\\\"");
    private static final Pattern JSON_INT = Pattern.compile("\\\"%s\\\"\\s*:\\s*(\\\\d+)");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/api/students", new StudentsHandler());
        server.createContext("/api/queries/food-allergens", new FoodAllergensHandler());
        server.createContext("/api/queries/unsafe-foods", new UnsafeFoodsHandler());
        server.createContext("/api/queries/safe-foods", new SafeFoodsHandler());

        server.createContext("/assets/", new StaticAssetsHandler());
        server.createContext("/", new IndexHandler());

        server.start();
        System.out.println("Web UI started at http://localhost:" + PORT);
    }

    private static class IndexHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String requestPath = exchange.getRequestURI().getPath();
            if (!"/".equals(requestPath) && !"/index.html".equals(requestPath)) {
                sendJson(exchange, 404, "{\"error\":\"Not found\"}");
                return;
            }

            Path indexPath = WEB_ROOT.resolve("index.html").normalize();
            if (!Files.exists(indexPath)) {
                sendJson(exchange, 500, "{\"error\":\"UI file missing\"}");
                return;
            }

            byte[] body = Files.readAllBytes(indexPath);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        }
    }

    private static class StaticAssetsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String requestPath = exchange.getRequestURI().getPath();
            String relative = requestPath.replaceFirst("^/assets/", "");
            if (relative.contains("..")) {
                sendJson(exchange, 400, "{\"error\":\"Invalid asset path\"}");
                return;
            }

            Path filePath = WEB_ROOT.resolve("assets").resolve(relative).normalize();
            if (!filePath.startsWith(WEB_ROOT.resolve("assets")) || !Files.exists(filePath)) {
                sendJson(exchange, 404, "{\"error\":\"Asset not found\"}");
                return;
            }

            String contentType = contentTypeFor(filePath);
            byte[] body = Files.readAllBytes(filePath);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        }
    }

    private static class StudentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("OPTIONS".equalsIgnoreCase(method)) {
                handlePreflight(exchange);
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                if ("GET".equalsIgnoreCase(method) && "/api/students".equals(path)) {
                    handleGetStudents(exchange, conn);
                    return;
                }

                if ("POST".equalsIgnoreCase(method) && "/api/students".equals(path)) {
                    handleInsertStudent(exchange, conn);
                    return;
                }

                if ("PUT".equalsIgnoreCase(method) && "/api/students".equals(path)) {
                    handleUpdateStudent(exchange, conn);
                    return;
                }

                if ("DELETE".equalsIgnoreCase(method) && path.startsWith("/api/students/")) {
                    handleDeleteStudent(exchange, conn, path);
                    return;
                }

                sendJson(exchange, 405, "{\"error\":\"Unsupported method or path\"}");
            } catch (SQLException e) {
                sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        }

        private void handleGetStudents(HttpExchange exchange, Connection conn) throws IOException, SQLException {
            String sql = "SELECT student_id, name, hostel, contact FROM Student ORDER BY student_id";
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                StringBuilder json = new StringBuilder("[");
                boolean first = true;
                while (rs.next()) {
                    if (!first) {
                        json.append(',');
                    }
                    first = false;
                    json.append("{\"studentId\":")
                            .append(rs.getInt("student_id"))
                            .append(",\"name\":\"")
                            .append(escapeJson(rs.getString("name")))
                            .append("\",\"hostel\":\"")
                            .append(escapeJson(rs.getString("hostel")))
                            .append("\",\"contact\":\"")
                            .append(escapeJson(rs.getString("contact")))
                            .append("\"}");
                }
                json.append(']');
                sendJson(exchange, 200, json.toString());
            }
        }

        private void handleInsertStudent(HttpExchange exchange, Connection conn) throws IOException, SQLException {
            String body = readBody(exchange);
            String name = getJsonString(body, "name");
            String hostel = getJsonString(body, "hostel");
            String contact = getJsonString(body, "contact");

            if (isBlank(name) || isBlank(hostel) || isBlank(contact)) {
                sendJson(exchange, 400, "{\"error\":\"name, hostel, contact are required\"}");
                return;
            }

            String sql = "INSERT INTO Student (name, hostel, contact) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, name);
                stmt.setString(2, hostel);
                stmt.setString(3, contact);
                stmt.executeUpdate();

                int generatedId = -1;
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                    }
                }

                String response = "{\"message\":\"Student created\",\"studentId\":" + generatedId + "}";
                sendJson(exchange, 201, response);
            }
        }

        private void handleUpdateStudent(HttpExchange exchange, Connection conn) throws IOException, SQLException {
            String body = readBody(exchange);
            Integer studentId = getJsonInt(body, "studentId");
            String name = getJsonString(body, "name");
            String hostel = getJsonString(body, "hostel");
            String contact = getJsonString(body, "contact");

            if (studentId == null || isBlank(name) || isBlank(hostel) || isBlank(contact)) {
                sendJson(exchange, 400, "{\"error\":\"studentId, name, hostel, contact are required\"}");
                return;
            }

            String sql = "UPDATE Student SET name = ?, hostel = ?, contact = ? WHERE student_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, name);
                stmt.setString(2, hostel);
                stmt.setString(3, contact);
                stmt.setInt(4, studentId);

                int rows = stmt.executeUpdate();
                if (rows == 0) {
                    sendJson(exchange, 404, "{\"error\":\"Student not found\"}");
                    return;
                }

                sendJson(exchange, 200, "{\"message\":\"Student updated\"}");
            }
        }

        private void handleDeleteStudent(HttpExchange exchange, Connection conn, String path) throws IOException, SQLException {
            String idPart = path.substring("/api/students/".length());
            int studentId;
            try {
                studentId = Integer.parseInt(idPart);
            } catch (NumberFormatException e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid student id\"}");
                return;
            }

            String sql = "DELETE FROM Student WHERE student_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, studentId);
                int rows = stmt.executeUpdate();
                if (rows == 0) {
                    sendJson(exchange, 404, "{\"error\":\"Student not found\"}");
                    return;
                }
                sendJson(exchange, 200, "{\"message\":\"Student deleted\"}");
            }
        }
    }

    private static class FoodAllergensHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
            String foodName = params.getOrDefault("foodName", "");
            if (isBlank(foodName)) {
                sendJson(exchange, 400, "{\"error\":\"foodName query parameter is required\"}");
                return;
            }

            String sql = """
                    SELECT f.food_name, a.allergen_name
                    FROM Food_Item f
                    JOIN Food_Allergen fa ON f.food_id = fa.food_id
                    JOIN Allergen a ON fa.allergen_id = a.allergen_id
                    WHERE f.food_name = ?
                    ORDER BY a.allergen_name
                    """;

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, foodName);
                try (ResultSet rs = stmt.executeQuery()) {
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) {
                            json.append(',');
                        }
                        first = false;
                        json.append("{\"foodName\":\"")
                                .append(escapeJson(rs.getString("food_name")))
                                .append("\",\"allergenName\":\"")
                                .append(escapeJson(rs.getString("allergen_name")))
                                .append("\"}");
                    }
                    json.append(']');
                    sendJson(exchange, 200, json.toString());
                }
            } catch (SQLException e) {
                sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        }
    }

    private static class UnsafeFoodsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
            Integer studentId = parseInt(params.get("studentId"));
            if (studentId == null) {
                sendJson(exchange, 400, "{\"error\":\"studentId query parameter is required\"}");
                return;
            }

            String sql = """
                    SELECT DISTINCT s.name AS student_name, f.food_name, a.allergen_name
                    FROM Student s
                    JOIN Student_Allergy sa ON s.student_id = sa.student_id
                    JOIN Allergen a ON sa.allergen_id = a.allergen_id
                    JOIN Food_Allergen fa ON a.allergen_id = fa.allergen_id
                    JOIN Food_Item f ON fa.food_id = f.food_id
                    WHERE s.student_id = ?
                    ORDER BY f.food_name, a.allergen_name
                    """;

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, studentId);
                try (ResultSet rs = stmt.executeQuery()) {
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) {
                            json.append(',');
                        }
                        first = false;
                        json.append("{\"studentName\":\"")
                                .append(escapeJson(rs.getString("student_name")))
                                .append("\",\"foodName\":\"")
                                .append(escapeJson(rs.getString("food_name")))
                                .append("\",\"allergenName\":\"")
                                .append(escapeJson(rs.getString("allergen_name")))
                                .append("\"}");
                    }
                    json.append(']');
                    sendJson(exchange, 200, json.toString());
                }
            } catch (SQLException e) {
                sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        }
    }

    private static class SafeFoodsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
            Integer studentId = parseInt(params.get("studentId"));
            if (studentId == null) {
                sendJson(exchange, 400, "{\"error\":\"studentId query parameter is required\"}");
                return;
            }

            String sql = """
                    SELECT f.food_name, f.category
                    FROM Food_Item f
                    WHERE f.food_id NOT IN (
                        SELECT fa.food_id
                        FROM Food_Allergen fa
                        JOIN Student_Allergy sa ON fa.allergen_id = sa.allergen_id
                        WHERE sa.student_id = ?
                    )
                    ORDER BY f.food_name
                    """;

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, studentId);
                try (ResultSet rs = stmt.executeQuery()) {
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) {
                            json.append(',');
                        }
                        first = false;
                        json.append("{\"foodName\":\"")
                                .append(escapeJson(rs.getString("food_name")))
                                .append("\",\"category\":\"")
                                .append(escapeJson(rs.getString("category")))
                                .append("\"}");
                    }
                    json.append(']');
                    sendJson(exchange, 200, json.toString());
                }
            } catch (SQLException e) {
                sendJson(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        }
    }

    private static void handlePreflight(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(204, -1);
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> params = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return params;
        }

        String[] pairs = rawQuery.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            String key = urlDecode(kv[0]);
            String value = kv.length > 1 ? urlDecode(kv[1]) : "";
            params.put(key, value);
        }
        return params;
    }

    private static String getJsonString(String body, String key) {
        Pattern p = Pattern.compile(String.format(JSON_STRING.pattern(), Pattern.quote(key)));
        Matcher m = p.matcher(body);
        if (m.find()) {
            return unescapeJson(m.group(1));
        }
        return null;
    }

    private static Integer getJsonInt(String body, String key) {
        Pattern p = Pattern.compile(String.format(JSON_INT.pattern(), Pattern.quote(key)));
        Matcher m = p.matcher(body);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return null;
    }

    private static Integer parseInt(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String urlDecode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String contentTypeFor(Path path) {
        String fileName = path.getFileName().toString().toLowerCase();
        if (fileName.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }
        if (fileName.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }
        if (fileName.endsWith(".svg")) {
            return "image/svg+xml";
        }
        return "application/octet-stream";
    }

    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String unescapeJson(String value) {
        return value
                .replace("\\\"", "\"")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\\", "\\");
    }
}
