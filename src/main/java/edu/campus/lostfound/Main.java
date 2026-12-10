package edu.campus.lostfound;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws IOException {
        LostFoundPortal portal = new LostFoundPortal();

        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.createContext("/", exchange -> portal.handleRequest(exchange));
        server.start();

        System.out.println("Campus Lost and Found Portal is running.");
        System.out.println("Open http://localhost:8000 in your browser.");
    }
}

class LostFoundPortal {
    private Item[] items = new Item[100];
    private int itemCount = 0;

    public void handleRequest(HttpExchange exchange) throws IOException {
        if (exchange.getRequestMethod().equals("POST")) {
            String formData = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            processForm(formData);
        }

        String searchText = "";
        if (exchange.getRequestURI().getRawQuery() != null) {
            searchText = getValue(exchange.getRequestURI().getRawQuery(), "search");
        }

        String page = makePage(searchText);
        byte[] pageBytes = page.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, pageBytes.length);

        OutputStream output = exchange.getResponseBody();
        output.write(pageBytes);
        output.close();
    }

    private void processForm(String formData) {
        String action = getValue(formData, "action");

        if (action.equals("report")) {
            addItem(formData);
        } else if (action.equals("return")) {
            markReturned(getValue(formData, "id"));
        }
    }

    private void addItem(String formData) {
        if (itemCount == items.length) {
            return;
        }

        String type = getValue(formData, "type");
        String name = getValue(formData, "name");
        String category = getValue(formData, "category");
        String location = getValue(formData, "location");
        String contact = getValue(formData, "contact");

        int id = itemCount + 1;

        if (type.equals("Lost")) {
            items[itemCount] = new LostItem(id, name, category, location, contact);
        } else {
            items[itemCount] = new FoundItem(id, name, category, location, contact);
        }

        itemCount++;
    }

    private void markReturned(String idText) {
        try {
            int id = Integer.parseInt(idText);

            for (int i = 0; i < itemCount; i++) {
                if (items[i].getId() == id) {
                    items[i].markReturned();
                    break;
                }
            }
        } catch (NumberFormatException exception) {
            // Ignore an empty or invalid report ID.
        }
    }

    private String getValue(String formData, String key) {
        String[] parts = formData.split("&");

        for (String part : parts) {
            String[] pair = part.split("=", 2);

            if (pair.length == 2 && pair[0].equals(key)) {
                return URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
            }
        }

        return "";
    }

    private String makePage(String searchText) {
        String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Campus Lost and Found Portal</title>
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            background: #f2f5f9;
                            margin: 0;
                            color: #243247;
                        }
                        header {
                            background: #173b63;
                            color: white;
                            padding: 25px;
                            text-align: center;
                        }
                        main {
                            max-width: 900px;
                            margin: 25px auto;
                            padding: 0 15px;
                        }
                        section, .item {
                            background: white;
                            padding: 20px;
                            margin-bottom: 18px;
                            border-radius: 10px;
                            box-shadow: 0 2px 8px #00000010;
                        }
                        input, select, button {
                            box-sizing: border-box;
                            width: 100%;
                            padding: 11px;
                            margin: 7px 0 13px;
                            border: 1px solid #cbd5e1;
                            border-radius: 6px;
                            font-size: 15px;
                        }
                        button {
                            background: #1769aa;
                            color: white;
                            border: 0;
                            cursor: pointer;
                        }
                        .return-button {
                            width: auto;
                            padding: 8px 14px;
                        }
                        .status {
                            color: #176b45;
                            font-weight: bold;
                        }
                        .columns {
                            display: grid;
                            grid-template-columns: 1fr 1fr;
                            gap: 18px;
                        }
                        @media (max-width: 650px) {
                            .columns { grid-template-columns: 1fr; }
                        }
                    </style>
                </head>
                <body>
                    <header>
                        <h1>Campus Lost and Found Portal</h1>
                        <p>Report lost items and help return found belongings.</p>
                    </header>
                    <main>
                        <div class="columns">
                            <section>
                                <h2>Report an Item</h2>
                                <form method="post">
                                    <input type="hidden" name="action" value="report">
                                    <label>Report type</label>
                                    <select name="type">
                                        <option value="Lost">I lost an item</option>
                                        <option value="Found">I found an item</option>
                                    </select>
                                    <label>Item name</label>
                                    <input name="name" required>
                                    <label>Category</label>
                                    <input name="category" required>
                                    <label>Location</label>
                                    <input name="location" required>
                                    <label>Contact details</label>
                                    <input name="contact" required>
                                    <button type="submit">Submit Report</button>
                                </form>
                            </section>
                            <section>
                                <h2>Find an Item</h2>
                                <form method="get">
                                    <label>Search by item name</label>
                                    <input name="search" placeholder="Enter item name">
                                    <button type="submit">Search</button>
                                </form>
                                <p>Check the reports below to find a matching item.</p>
                            </section>
                        </div>
                        <section>
                            <h2>All Reports</h2>
                """;

        html += "<p>Reports are listed below. Search using the box above.</p>";

        int shownCount = 0;
        for (int i = 0; i < itemCount; i++) {
            if (searchText.isEmpty()
                    || items[i].getName().toLowerCase().contains(searchText.toLowerCase())) {
                html += items[i].makeCard();
                shownCount++;
            }
        }

        if (shownCount == 0) {
            html += "<p>No matching reports were found.</p>";
        }

        html += """
                        </section>
                        <section>
                            <h2>Update Report Status</h2>
                            <form method="post">
                                <input type="hidden" name="action" value="return">
                                <label>Report ID</label>
                                <input type="number" name="id" min="1" required>
                                <button type="submit">Mark as Returned</button>
                            </form>
                        </section>
                    </main>
                </body>
                </html>
                """;

        return html;
    }
}

class Item {
    private int id;
    private String type;
    private String name;
    private String category;
    private String location;
    private String contact;
    private String status;

    public Item(int id, String type, String name, String category, String location, String contact) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.category = category;
        this.location = location;
        this.contact = contact;
        this.status = "Open";
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void markReturned() {
        status = "Returned";
    }

    public String makeCard() {
        return "<div class='item'>"
                + "<h3>Report #" + id + " - " + escapeHtml(name) + "</h3>"
                + "<p><b>Type:</b> " + type + "</p>"
                + "<p><b>Category:</b> " + escapeHtml(category) + "</p>"
                + "<p><b>Location:</b> " + escapeHtml(location) + "</p>"
                + "<p><b>Contact:</b> " + escapeHtml(contact) + "</p>"
                + "<p class='status'>Status: " + status + "</p>"
                + "</div>";
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}

class LostItem extends Item {
    public LostItem(int id, String name, String category, String location, String contact) {
        super(id, "Lost", name, category, location, contact);
    }
}

class FoundItem extends Item {
    public FoundItem(int id, String name, String category, String location, String contact) {
        super(id, "Found", name, category, location, contact);
    }
}
