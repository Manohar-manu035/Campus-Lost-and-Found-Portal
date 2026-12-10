package edu.campus.lostfound;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Campus Lost and Found Portal
 * Java handles the application logic and file storage.
 * HTML and CSS provide the website interface.
 */
public class Main {
    private static final int PORT = 8080;
    private static final Path DATA_FILE = Path.of("items.txt");
    private static final Path HTML_FILE = Path.of("src/main/resources/static/index.html");
    private static final Path CSS_FILE = Path.of("src/main/resources/static/style.css");

    private final List<Item> items = new ArrayList<>();

    public Main() {
        loadItems();
    }

    public static void main(String[] args) throws IOException {
        Main portal = new Main();

        // HttpServer is included with the JDK. No web framework is needed.
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", portal::handleRequest);
        server.start();

        System.out.println("Campus Lost and Found Portal is running.");
        System.out.println("Open http://localhost:" + PORT + " in your browser.");
    }

    private void handleRequest(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if (path.equals("/style.css")) {
                sendFile(exchange, CSS_FILE, "text/css; charset=UTF-8");
                return;
            }

            // Switch selects the action based on the requested website path.
            switch (path) {
                case "/":
                    showHomePage(exchange, "");
                    break;
                case "/search":
                    String keyword = getQueryParameters(exchange).getOrDefault("q", "");
                    showHomePage(exchange, keyword);
                    break;
                case "/report":
                    if (method.equals("POST")) {
                        reportItem(exchange);
                    } else {
                        redirect(exchange, "/");
                    }
                    break;
                case "/returned":
                    if (method.equals("POST")) {
                        markAsReturned(exchange);
                    } else {
                        redirect(exchange, "/");
                    }
                    break;
                default:
                    sendResponse(exchange, 404, "Page not found", "text/plain; charset=UTF-8");
            }
        } catch (Exception exception) {
            sendResponse(exchange, 500,
                    "Something went wrong. Please check the server terminal.",
                    "text/plain; charset=UTF-8");
            System.out.println("Request error: " + exception.getMessage());
        }
    }

    private void showHomePage(HttpExchange exchange, String keyword) throws IOException {
        String html = Files.readString(HTML_FILE, StandardCharsets.UTF_8);
        StringBuilder rows = new StringBuilder();

        int visibleCount = 0;
        int openCount = 0;
        int returnedCount = 0;

        for (Item item : items) {
            if (item.status.equals("Open")) {
                openCount++;
            } else {
                returnedCount++;
            }

            boolean matches = item.name.toLowerCase().contains(keyword.toLowerCase())
                    || item.category.toLowerCase().contains(keyword.toLowerCase())
                    || item.location.toLowerCase().contains(keyword.toLowerCase())
                    || item.type.toLowerCase().contains(keyword.toLowerCase());

            if (matches) {
                visibleCount++;
                rows.append("<tr>")
                    .append("<td>").append(item.id).append("</td>")
                    .append("<td><span class='type ").append(item.type.toLowerCase())
                    .append("'>").append(escapeHtml(item.type)).append("</span></td>")
                    .append("<td><strong>").append(escapeHtml(item.name)).append("</strong></td>")
                    .append("<td>").append(escapeHtml(item.category)).append("</td>")
                    .append("<td>").append(escapeHtml(item.location)).append("</td>")
                    .append("<td>").append(escapeHtml(item.contact)).append("</td>")
                    .append("<td><span class='status ").append(item.status.toLowerCase())
                    .append("'>").append(escapeHtml(item.status)).append("</span></td>")
                    .append("<td>");

                if (item.status.equals("Open")) {
                    rows.append("<form action='/returned' method='post' class='inline-form'>")
                        .append("<input type='hidden' name='id' value='").append(item.id).append("'>")
                        .append("<button class='small-button' type='submit'>Mark returned</button>")
                        .append("</form>");
                } else {
                    rows.append("<span class='done-label'>Completed</span>");
                }
                rows.append("</td></tr>");
            }
        }

        if (visibleCount == 0) {
            rows.append("<tr><td colspan='8' class='empty-state'>")
                .append(keyword.isEmpty() ? "No reports yet. Add the first report above."
                        : "No matching items found. Try another search.")
                .append("</td></tr>");
        }

        html = html.replace("{{ITEM_ROWS}}", rows.toString());
        html = html.replace("{{TOTAL_COUNT}}", String.valueOf(items.size()));
        html = html.replace("{{OPEN_COUNT}}", String.valueOf(openCount));
        html = html.replace("{{RETURNED_COUNT}}", String.valueOf(returnedCount));
        html = html.replace("{{SEARCH_VALUE}}", escapeHtml(keyword));

        sendResponse(exchange, 200, html, "text/html; charset=UTF-8");
    }

    private void reportItem(HttpExchange exchange) throws IOException {
        Map<String, String> form = readFormData(exchange);
        String type = form.getOrDefault("type", "Lost");
        String name = form.getOrDefault("name", "").trim();
        String category = form.getOrDefault("category", "").trim();
        String location = form.getOrDefault("location", "").trim();
        String contact = form.getOrDefault("contact", "").trim();

        if (name.isEmpty() || category.isEmpty() || location.isEmpty() || contact.isEmpty()) {
            redirect(exchange, "/?error=empty");
            return;
        }

        if (!type.equals("Lost") && !type.equals("Found")) {
            type = "Lost";
        }

        int nextId = 1;
        for (Item item : items) {
            if (item.id >= nextId) {
                nextId = item.id + 1;
            }
        }

        Item newItem = new Item(nextId, type, name, category, location, contact, "Open");
        items.add(newItem);

        if (saveItems()) {
            redirect(exchange, "/?success=reported");
        } else {
            items.remove(newItem);
            redirect(exchange, "/?error=save");
        }
    }

    private void markAsReturned(HttpExchange exchange) throws IOException {
        Map<String, String> form = readFormData(exchange);
        String idText = form.getOrDefault("id", "");

        try {
            int id = Integer.parseInt(idText);
            for (Item item : items) {
                if (item.id == id) {
                    item.status = "Returned";
                    saveItems();
                    break;
                }
            }
        } catch (NumberFormatException exception) {
            System.out.println("Invalid item number.");
        }

        redirect(exchange, "/");
    }

    private void loadItems() {
        if (!Files.exists(DATA_FILE)) {
            return;
        }

        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);
                if (fields.length == 7) {
                    Item item = new Item(
                            Integer.parseInt(fields[0]),
                            decode(fields[1]), decode(fields[2]), decode(fields[3]),
                            decode(fields[4]), decode(fields[5]), decode(fields[6]));
                    items.add(item);
                }
            }
        } catch (IOException | IllegalArgumentException exception) {
            System.out.println("Could not load saved reports: " + exception.getMessage());
        }
    }

    private boolean saveItems() {
        List<String> lines = new ArrayList<>();

        for (Item item : items) {
            String line = item.id + "," + encode(item.type) + "," + encode(item.name)
                    + "," + encode(item.category) + "," + encode(item.location)
                    + "," + encode(item.contact) + "," + encode(item.status);
            lines.add(line);
        }

        try {
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
            return true;
        } catch (IOException exception) {
            System.out.println("Could not save reports: " + exception.getMessage());
            return false;
        }
    }

    private Map<String, String> readFormData(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseParameters(body);
    }

    private Map<String, String> getQueryParameters(HttpExchange exchange) {
        String query = exchange.getRequestURI().getRawQuery();
        return parseParameters(query == null ? "" : query);
    }

    private Map<String, String> parseParameters(String data) {
        Map<String, String> values = new LinkedHashMap<>();

        for (String pair : data.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }

            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            values.put(key, value);
        }
        return values;
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private void sendFile(HttpExchange exchange, Path file, String contentType) throws IOException {
        if (!Files.exists(file)) {
            sendResponse(exchange, 404, "File not found: " + file, "text/plain; charset=UTF-8");
            return;
        }
        sendResponse(exchange, 200, Files.readString(file, StandardCharsets.UTF_8), contentType);
    }

    private void sendResponse(HttpExchange exchange, int status, String response,
                              String contentType) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private void redirect(HttpExchange exchange, String destination) throws IOException {
        exchange.getResponseHeaders().set("Location", destination);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    // Item is a class. Each report is stored as an Item object.
    private static class Item {
        int id;
        String type;
        String name;
        String category;
        String location;
        String contact;
        String status;

        Item(int id, String type, String name, String category,
             String location, String contact, String status) {
            this.id = id;
            this.type = type;
            this.name = name;
            this.category = category;
            this.location = location;
            this.contact = contact;
            this.status = status;
        }
    }
}
