import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    private static final LostFoundService service = new LostFoundService();
    private static final User currentAdmin = new Admin("ADMIN-1", "Campus Admin");

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", exchange -> {
            Path htmlPath = Path.of("web/index.html");
            if (!Files.exists(htmlPath)) {
                sendResponse(exchange, 404, "text/plain", "web/index.html not found!");
                return;
            }
            byte[] bytes = Files.readAllBytes(htmlPath);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.createContext("/api/items", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Item> list = service.getAllItems();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    json.append(list.get(i).toJson());
                    if (i < list.size() - 1) json.append(",");
                }
                json.append("]");
                sendResponse(exchange, 200, "application/json", json.toString());
            } else if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> data = parseForm(readBody(exchange));
                Item item = service.addItem(
                        data.getOrDefault("title", "Untitled"),
                        data.getOrDefault("type", "LOST"),
                        data.getOrDefault("location", "Campus"),
                        data.getOrDefault("date", ""),
                        data.getOrDefault("contact", ""),
                        data.getOrDefault("description", "")
                );
                sendResponse(exchange, 201, "application/json", item.toJson());
            }
        });

        server.createContext("/api/claim", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> data = parseForm(readBody(exchange));
                int id = Integer.parseInt(data.getOrDefault("id", "-1"));
                boolean ok = service.markClaimed(id);
                sendResponse(exchange, ok ? 200 : 404, "application/json", "{\"success\":" + ok + "}");
            }
        });

        server.createContext("/api/delete", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> data = parseForm(readBody(exchange));
                int id = Integer.parseInt(data.getOrDefault("id", "-1"));
                boolean ok = service.deleteItem(id, currentAdmin);
                sendResponse(exchange, ok ? 200 : 403, "application/json", "{\"success\":" + ok + "}");
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Server running at: http://localhost:" + port);
    }

    private static String readBody(com.sun.net.httpserver.HttpExchange exchange) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isEmpty()) return map;
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private static void sendResponse(com.sun.net.httpserver.HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}