package com.bharathi.cloudsim;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Tiny REST API for the Cloud Resource Simulator (JDK built-in HTTP server). */
public class App {
    private static final SimulationService SERVICE = new SimulationService();

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", App::route);
        server.start();
        System.out.println("Cloud Simulation Service listening on port " + port);
    }

    private static void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String[] parts = ex.getRequestURI().getPath().replaceAll("^/+|/+$", "").split("/");
        Map<String, String> q = query(ex.getRequestURI().getRawQuery());
        try {
            if (method.equals("GET") && parts[0].equals("health")) {
                send(ex, 200, "{\"status\":\"UP\"}");
            } else if (method.equals("GET") && parts[0].equals("cost")) {
                send(ex, 200, "{\"runningHourlyCost\":" + String.format("%.4f", SERVICE.runningHourlyCost()) + "}");
            } else if (parts[0].equals("resources")) {
                resources(ex, method, parts, q);
            } else {
                send(ex, 404, Json.error("not found"));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            send(ex, 400, Json.error(e.getMessage()));
        } catch (Exception e) {
            send(ex, 500, Json.error("internal error"));
        }
    }

    private static void resources(HttpExchange ex, String method, String[] parts, Map<String, String> q) throws IOException {
        if (parts.length == 1 && method.equals("GET")) {
            List<Resource> all = SERVICE.list();
            send(ex, 200, "[" + all.stream().map(Resource::toJson).collect(Collectors.joining(",")) + "]");
        } else if (parts.length == 1 && method.equals("POST")) {
            String type = q.getOrDefault("type", "");
            String name = q.get("name");
            Resource r = switch (type) {
                case "vm" -> SERVICE.createVm(name, num(q, "vcpus", 1), num(q, "memoryGb", 1));
                case "bucket" -> SERVICE.createBucket(name, num(q, "sizeGb", 1));
                default -> throw new IllegalArgumentException("type must be 'vm' or 'bucket'");
            };
            send(ex, 201, r.toJson());
        } else if (parts.length >= 2) {
            Resource r = SERVICE.get(parts[1]);
            if (r == null) { send(ex, 404, Json.error("resource not found")); return; }
            if (parts.length == 2 && method.equals("GET")) {
                send(ex, 200, r.toJson());
            } else if (parts.length == 2 && method.equals("DELETE")) {
                SERVICE.delete(parts[1]);
                send(ex, 200, "{\"deleted\":\"" + Json.escape(parts[1]) + "\"}");
            } else if (parts.length == 3 && method.equals("POST") && parts[2].equals("start")) {
                r.start();
                send(ex, 200, r.toJson());
            } else if (parts.length == 3 && method.equals("POST") && parts[2].equals("stop")) {
                r.stop();
                send(ex, 200, r.toJson());
            } else {
                send(ex, 405, Json.error("method not allowed"));
            }
        } else {
            send(ex, 405, Json.error("method not allowed"));
        }
    }

    private static int num(Map<String, String> q, String key, int fallback) {
        String v = q.get(key);
        if (v == null) return fallback;
        try { return Integer.parseInt(v); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(key + " must be a number"); }
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> m = new HashMap<>();
        if (raw == null) return m;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                m.put(java.net.URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                      java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return m;
    }

    private static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        try (var os = ex.getResponseBody()) { os.write(bytes); }
    }
}
