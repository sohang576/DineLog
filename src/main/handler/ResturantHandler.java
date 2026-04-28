package main.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import main.dao.ResturantDAO;
import main.model.Resturant;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

public class ResturantHandler implements HttpHandler {

    private final ResturantDAO dao = new ResturantDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // CORS headers — allows frontend to call this API
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().add("Content-Type", "application/json");

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath(); // e.g. /restaurants/top

        try {
            if (method.equalsIgnoreCase("OPTIONS")) {
                // Preflight request — just respond OK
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

        if (path.equals("/restaurants/top")) {
            // GET /restaurants/top → top rated
            List<Resturant> list = dao.getTopRated();
            sendResponse(exchange, 200, toJsonArray(list));

        } else if (path.startsWith("/restaurants/cuisine/")) {
            // GET /restaurants/cuisine/indian → filter by cuisine
            String cuisine = path.replace("/restaurants/cuisine/", "");
            List<Resturant> list = dao.getByCuisine(cuisine);
            sendResponse(exchange, 200, toJsonArray(list));

        } else {
            // GET /restaurants → all restaurants
            List<Resturant> list = dao.getAll();
            sendResponse(exchange, 200, toJsonArray(list));
        }
    }

    // ─── POST ──────────────────────────────────────────────
    private void handlePost(HttpExchange exchange) throws SQLException, IOException {
        // Read request body
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        // Parse JSON manually
        Resturant r = new Resturant();
        r.setName(parseField(body, "name"));
        r.setCuisine(parseField(body, "cuisine"));
        r.setLocation(parseField(body, "location"));
        r.setPriceRange(parseField(body, "priceRange"));

        dao.add(r);
        sendResponse(exchange, 201, "{\"message\":\"Restaurant added successfully\"}");
    }

    // ─── DELETE ────────────────────────────────────────────
    private void handleDelete(HttpExchange exchange, String path) throws SQLException, IOException {
        // path = /restaurants/3
        try {
            int id = Integer.parseInt(path.replace("/restaurants/", ""));
            dao.delete(id);
            sendResponse(exchange, 200, "{\"message\":\"Restaurant deleted successfully\"}");
        } catch (NumberFormatException e) {
            sendResponse(exchange, 400, "{\"error\":\"Invalid ID\"}");
        }
    }

    // ─── HELPERS ───────────────────────────────────────────

    // Converts list of restaurants to JSON array string
    private String toJsonArray(List<Resturant> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Resturant r = list.get(i);
            sb.append("{")
                    .append("\"id\":").append(r.getId()).append(",")
                    .append("\"name\":\"").append(r.getName()).append("\",")
                    .append("\"cuisine\":\"").append(r.getCuisine()).append("\",")
                    .append("\"location\":\"").append(r.getLocation()).append("\",")
                    .append("\"priceRange\":\"").append(r.getPriceRange()).append("\",")
                    .append("\"addedOn\":\"").append(r.getAddedOn()).append("\"")
                    .append("}");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    // Parses a single field from a raw JSON string
    // e.g. parseField(body, "name") from {"name":"Arsalan","cuisine":"Biryani"}
    private String parseField(String json, String field) {
        String key = "\"" + field + "\":\"";
        int start = json.indexOf(key);
        if (start == -1) return "";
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