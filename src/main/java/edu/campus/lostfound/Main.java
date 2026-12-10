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

public class Main {
    private static final int PORT = 8080;
    private static final Path DATA_FILE = Path.of("items.txt");
    private static final Path HTML_FILE = Path.of("src/main/resources/static/index.html");
    private static final Path CSS_FILE = Path.of("src/main/resources/static/style.css");

    // ArrayList stores all report objects.
    private ArrayList<Item> items = new ArrayList<Item>();

    // Constructor loads saved reports when the program starts.
    public Main() {
        loadItems();
    }

    // Main method starts the website.
    public static void main(String[] args) throws IOException {
        Main portal = new Main();
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", exchange -> portal.handleRequest(exchange));
        server.start();

        System.out.println("Campus Lost and Found Portal is running.");
        System.out.println("Open http://localhost:" + PORT + " in your browser.");
    }

    // Checks which page or form the browser requested.
    private void handleRequest(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if (path.equals("/style.css")) {
                sendFile(exchange, CSS_FILE, "text/css; charset=UTF-8");
                return;
            }

            switch (path) {
                case "/":
                    showHomePage(exchange, "");
                    break;
                case "/search":
                    String word = getValue(exchange.getRequestURI().getRawQuery(), "q");
                    showHomePage(exchange, word);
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
                    break;
            }
        } catch (Exception e) {
            sendResponse(exchange, 500, "Something went wrong. Please check the server terminal.",
                    "text/plain; charset=UTF-8");
            System.out.println("Request error: " + e.getMessage());
        }
    }

    // Displays the dashboard and reports table.
    private void showHomePage(HttpExchange exchange, String keyword) throws IOException {
        String html = Files.readString(HTML_FILE, StandardCharsets.UTF_8);
        String rows = "";
        int openCount = 0;
        int returnedCount = 0;
        int visibleCount = 0;

        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);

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
                rows = rows + "<tr>"
                        + "<td>" + item.id + "</td>"
                        + "<td><span class='type " + item.type.toLowerCase() + "'>" + escapeHtml(item.type) + "</span></td>"
                        + "<td><strong>" + escapeHtml(item.name) + "</strong></td>"
                        + "<td>" + escapeHtml(item.category) + "</td>"
                        + "<td>" + escapeHtml(item.location) + "</td>"
                        + "<td>" + escapeHtml(item.contact) + "</td>"
                        + "<td><span class='status " + item.status.toLowerCase() + "'>" + escapeHtml(item.status) + "</span></td>"
                        + "<td>";

                if (item.status.equals("Open")) {
                    rows = rows + "<form action='/returned' method='post' class='inline-form'>"
                            + "<input type='hidden' name='id' value='" + item.id + "'>"
                            + "<button class='small-button' type='submit'>Mark returned</button></form>";
                } else {
                    rows = rows + "<span class='done-label'>Completed</span>";
                }
                rows = rows + "</td></tr>";
            }
        }

        if (visibleCount == 0) {
            if (keyword.isEmpty()) {
                rows = "<tr><td colspan='8' class='empty-state'>No reports yet. Add the first report above.</td></tr>";
            } else {
                rows = "<tr><td colspan='8' class='empty-state'>No matching items found. Try another search.</td></tr>";
            }
        }

        html = html.replace("{{ITEM_ROWS}}", rows);
        html = html.replace("{{TOTAL_COUNT}}", String.valueOf(items.size()));
        html = html.replace("{{OPEN_COUNT}}", String.valueOf(openCount));
        html = html.replace("{{RETURNED_COUNT}}", String.valueOf(returnedCount));
        html = html.replace("{{SEARCH_VALUE}}", escapeHtml(keyword));
        sendResponse(exchange, 200, html, "text/html; charset=UTF-8");
    }

    // Gets the form details and adds a new report.
    private void reportItem(HttpExchange exchange) throws IOException {
        String form = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String type = getValue(form, "type");
        String name = getValue(form, "name").trim();
        String category = getValue(form, "category").trim();
        String location = getValue(form, "location").trim();
        String contact = getValue(form, "contact").trim();

        if (type.isEmpty()) {
            type = "Lost";
        }

        if (name.isEmpty() || category.isEmpty() || location.isEmpty() || contact.isEmpty()) {
            redirect(exchange, "/?error=empty");
            return;
        }

        if (!type.equals("Lost") && !type.equals("Found")) {
            type = "Lost";
        }

        int nextId = 1;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id >= nextId) {
                nextId = items.get(i).id + 1;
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

    // Changes the selected report status to Returned.
    private void markAsReturned(HttpExchange exchange) throws IOException {
        String form = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String idText = getValue(form, "id");

        try {
            int id = Integer.parseInt(idText);
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).id == id) {
                    items.get(i).status = "Returned";
                    saveItems();
                    break;
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid item number.");
        }

        redirect(exchange, "/");
    }

    // Reads the saved reports when the program starts.
    private void loadItems() {
        if (!Files.exists(DATA_FILE)) {
            return;
        }

        try {
            ArrayList<String> lines = new ArrayList<String>(
                    Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8));

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (!line.isEmpty()) {
                    String[] data = line.split(",", -1);
                    if (data.length == 7) {
                        Item item = new Item(Integer.parseInt(data[0]), decode(data[1]), decode(data[2]),
                                decode(data[3]), decode(data[4]), decode(data[5]), decode(data[6]));
                        items.add(item);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Could not load saved reports: " + e.getMessage());
        }
    }

    // Saves all reports in the text file.
    private boolean saveItems() {
        ArrayList<String> lines = new ArrayList<String>();

        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            String line = item.id + "," + encode(item.type) + "," + encode(item.name)
                    + "," + encode(item.category) + "," + encode(item.location)
                    + "," + encode(item.contact) + "," + encode(item.status);
            lines.add(line);
        }

        try {
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save reports: " + e.getMessage());
            return false;
        }
    }

    // Finds one value inside form data, for example name=Bag.
    private String getValue(String data, String wantedKey) {
        if (data == null || data.isEmpty()) {
            return "";
        }

        String[] pairs = data.split("&");
        for (int i = 0; i < pairs.length; i++) {
            String[] parts = pairs[i].split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = "";

            if (parts.length > 1) {
                value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
            }

            if (key.equals(wantedKey)) {
                return value;
            }
        }
        return "";
    }

    // Encodes text before saving it.
    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    // Decodes saved text when loading it.
    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    // Makes user-entered text safe to display on the website.
    private String escapeHtml(String value) {
        value = value.replace("&", "&amp;");
        value = value.replace("<", "&lt;");
        value = value.replace(">", "&gt;");
        value = value.replace("\"", "&quot;");
        value = value.replace("'", "&#39;");
        return value;
    }

    // Sends the CSS file to the browser.
    private void sendFile(HttpExchange exchange, Path file, String contentType) throws IOException {
        if (!Files.exists(file)) {
            sendResponse(exchange, 404, "File not found: " + file, "text/plain; charset=UTF-8");
            return;
        }
        String content = Files.readString(file, StandardCharsets.UTF_8);
        sendResponse(exchange, 200, content, contentType);
    }

    // Sends a page or message from Java to the browser.
    private void sendResponse(HttpExchange exchange, int status, String response, String contentType)
            throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    // Sends the browser to another address.
    private void redirect(HttpExchange exchange, String destination) throws IOException {
        exchange.getResponseHeaders().set("Location", destination);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    // Item class: every report is one Item object.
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