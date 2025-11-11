package fr.paladrillspigot;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.*;

public class CapeWebServer {
    
    private final fr.paladrillspigot.PalaDrillSpigot plugin;
    private final int port;
    private final String apiKey;
    private HttpServer server;
    
    public CapeWebServer(fr.paladrillspigot.PalaDrillSpigot plugin, int port, String apiKey) {
        this.plugin = plugin;
        this.port = port;
        this.apiKey = apiKey;
    }
    
    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext("/cape/", new CapeHandler());
            server.createContext("/changeCape", new ApiHandler());
            server.setExecutor(null);
            server.start();
            plugin.getLogger().info("PalaGuard listening on:" + port);
        } catch (IOException e) {
            plugin.getLogger().severe("Impossible to start the PalaGuard webserver: " + e.getMessage());
        }
    }
    
    public void stop() {
        if (server != null) {
            server.stop(0);
            plugin.getLogger().info("WebServer stopped");
        }
    }
    
    private class CapeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String uuid = path.substring(path.lastIndexOf('/') + 1);
            try {
                JsonObject capeData = plugin.getCapeManager().getCapeData(uuid);
                String response = capeData.toString();
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                plugin.getLogger().info("UUID: " + uuid + " asked cape");
            } catch (Exception e) {
                plugin.getLogger().info(e.toString());
                sendError(exchange, 500, "Cape not found");
            }
        }
    }
    
    private class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
            String key = params.get("key");
            String uuid = params.get("uuid");
            String capeURL = params.get("capeURL");
            
            if (key == null || !key.equals(apiKey)) {
                sendJsonError(exchange, 403, "Invalid or missing API key");
                return;
            }
            if (uuid == null) {
                sendJsonError(exchange, 400, "Missing uuid");
                return;
            }
            uuid = uuid.replaceAll("-", "");
            if (capeURL == null) {
                sendJsonError(exchange, 400, "Missing capeURL");
                return;
            }
            if (!plugin.getCapeManager().checkRateLimit(uuid)) {
                sendJsonError(exchange, 429, "Too many requests, slow down");
                return;
            }
            
            if (capeURL.equals("clear")) {
                boolean success = plugin.getCapeManager().clearCape(uuid);
                if (success) {
                    sendJsonSuccess(exchange, "Cape cleared");
                } else {
                    sendJsonError(exchange, 404, "No cape file found to delete");
                }
                return;
            }
            
            String finalUuid = uuid;
            plugin.getCapeManager().isValidUUID(uuid).thenAccept(isValid -> {
                if (!isValid) {
                    try {
                        sendJsonError(exchange, 404, "Player not found");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    return;
                }
                plugin.getCapeManager().downloadCape(finalUuid, capeURL).thenAccept(success -> {
                    try {
                        if (success) {
                            sendJsonSuccess(exchange, "Cape updated");
                        } else {
                            sendJsonError(exchange, 500, "Cape download failed");
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            });
        }
    }
    
    private Map<String, String> parseQuery(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null) return result;
        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length == 2) {
                result.put(pair[0], pair[1]);
            }
        }
        return result;
    }
    
    private void sendError(HttpExchange exchange, int code, String message) throws IOException {
        exchange.sendResponseHeaders(code, message.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(message.getBytes());
        os.close();
    }
    
    private void sendJsonError(HttpExchange exchange, int code, String error) throws IOException {
        JsonObject response = new JsonObject();
        response.addProperty("error", error);
        sendJsonResponse(exchange, code, response);
    }
    
    private void sendJsonSuccess(HttpExchange exchange, String message) throws IOException {
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.addProperty("message", message);
        sendJsonResponse(exchange, 200, response);
    }
    
    private void sendJsonResponse(HttpExchange exchange, int code, JsonObject json) throws IOException {
        String response = json.toString();
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}