package main.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import main.dao.VisitDAO;
import main.model.Visit;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

public class VisitHandler implements HttpHandler {

    private final VisitDAO dao = new VisitDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // CORS headers
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().add("Content-Type", "application/json");

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath(); // e.g. /visits/3

        try {
            if (method.equalsIgnoreCase("OPTIONS")) {
                sendResponse(exchange, 200, "{}");

            } else if (method.equalsIgnoreCase("GET")) {
                handleGet(exchange, path);

            } else if (method.equalsIgnoreCase("POST")) {
                handlePost(exchange);

            } else if (method.equalsIgnoreCase("DELETE")) {
                handleDelete(exchange, path);

            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }

        } catch (SQLException e) {
            sendResponse(exchange, 500, "{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }

    // ─── GET ───────────────────────────────────────────────
    private void handleGet(HttpExchange exchange, String path) throws SQLException, IOException {

        if (path.startsWith("/visits/restaurant/")) {
            // GET /visits/restaurant/2 → all visits for restaurant id 2
            try {
                int restaurantId = Integer.parseInt(path.replace("/visits/restaurant/", ""));
                List<Visit> list = dao.getByRestaurantId(restaurantId);
                sendResponse(exchange, 200, toJsonArray(list));
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"error\":\"Invalid restaurant ID\"}");
            }

        } else if (path.startsWith("/visits/rating/")) {
            // GET /visits/rating/4 → all visits with rating >= 4
            try {
                int minRating = Integer.parseInt(path.replace("/visits/rating/", ""));
                List<Visit> list = dao.getByMinRating(minRating);
                sendResponse(exchange, 200, toJsonArray(list));
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "{\"error\":\"Invalid rating\"}");
            }

        } else {
            // GET /visits → all visits
            List<Visit> list = dao.getAll();
            sendResponse(exchange, 200, toJsonArray(list));
        }
    }

    // ─── POST ──────────────────────────────────────────────
    private void handlePost(HttpExchange exchange) throws SQLException, IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        Visit v = new Visit();
        v.setRestaurantId(Integer.parseInt(parseField(body, "restaurantId")));
        v.setVisitDate(parseField(body, "visitDate"));
        v.setDishOrdered(parseField(body, "dishOrdered"));
        v.setRating(Integer.parseInt(parseField(body, "rating")));
        v.setNotes(parseField(body, "notes"));

        dao.add(v);
        sendResponse(exchange, 201, "{\"message\":\"Visit logged successfully\"}");
    }

    // ─── DELETE ────────────────────────────────────────────
    private void handleDelete(HttpExchange exchange, String path) throws SQLException, IOException {
        // path = /visits/3
        try {
            int id = Integer.parseInt(path.replace("/visits/", ""));
            dao.delete(id);
            sendResponse(exchange, 200, "{\"message\":\"Visit deleted successfully\"}");
        } catch (NumberFormatException e) {
            sendResponse(exchange, 400, "{\"error\":\"Invalid ID\"}");
        }
    }

    // ─── HELPERS ───────────────────────────────────────────

    // Converts list of visits to JSON array string
    private String toJsonArray(List<Visit> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Visit v = list.get(i);
            sb.append("{")
                    .append("\"id\":").append(v.getId()).append(",")
                    .append("\"restaurantId\":").append(v.getRestaurantId()).append(",")
                    .append("\"visitDate\":\"").append(v.getVisitDate()).append("\",")
                    .append("\"dishOrdered\":\"").append(v.getDishOrdered()).append("\",")
                    .append("\"rating\":").append(v.getRating()).append(",")
                    .append("\"notes\":\"").append(v.getNotes()).append("\"")
                    .append("}");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    // Parses a single field from raw JSON string
    private String parseField(String json, String field) {
        String key = "\"" + field + "\":\"";
        int start = json.indexOf(key);

        // Handle numeric fields (no quotes around value)
        if (start == -1) {
            key = "\"" + field + "\":";
            start = json.indexOf(key);
            if (start == -1) return "";
            start += key.length();
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return json.substring(start, end).trim();
        }

        start += key.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }

    // Sends HTTP response
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}