package com.permadigeofani.onboarding.server;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** A small in-memory API, so the tests run anywhere without a real system. */
public class DemoServer {
    private static final ObjectMapper JSON = new ObjectMapper();

    private final ProductService service;
    private final HttpServer server;

    public DemoServer(boolean withBug) throws IOException {
        service = new ProductService(withBug);
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", this::handle);
    }

    public String start() {
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    public void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            route(exchange);
        } catch (ApiException e) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("message", e.getMessage());
            error.put("field", e.field);
            send(exchange, e.httpStatus, error);
        } catch (RuntimeException e) {
            send(exchange, 500, Map.of("message", "Unexpected error"));
        }
    }

    private void route(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String[] path = exchange.getRequestURI().getPath().substring(1).split("/");
        String request = method + " " + path[0] + "/" + path.length;

        switch (request) {
            case "POST products/1" -> send(exchange, 201, service.create(readJson(exchange)).toJson());
            case "GET products/2" -> send(exchange, 200, service.find(id(path[1])).toJson());
            case "GET catalog/3" -> send(exchange, 200, service.findInCatalog(path[1], id(path[2])));
            case "PUT products/2" -> send(exchange, 200, service.perform(id(path[1]), "edit", readJson(exchange)).toJson());
            case "DELETE products/2" -> {
                service.perform(id(path[1]), "delete", Map.of());
                send(exchange, 204, null);
            }
            case "POST products/2" -> {
                if (!path[1].equals("upload")) {
                    throw new ApiException(404, "Not found");
                }
                String type = exchange.getRequestHeaders().getFirst("Content-Type");
                if (type == null || !type.startsWith("text/csv")) {
                    throw new ApiException(415, "Only CSV files are accepted");
                }
                send(exchange, 200, service.upload(readText(exchange)));
            }
            case "POST products/3" -> send(exchange, 200, service.perform(id(path[1]), path[2], readJson(exchange)).toJson());
            default -> throw new ApiException(404, "Not found");
        }
    }

    private static int id(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ApiException(404, "Not found");
        }
    }

    private static String readText(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static Map<String, Object> readJson(HttpExchange exchange) throws IOException {
        String body = readText(exchange);
        if (body.isBlank()) {
            return Map.of();
        }
        try {
            return JSON.readValue(body, new TypeReference<>() { });
        } catch (JsonProcessingException e) {
            throw new ApiException(400, "Body is not valid JSON");
        }
    }

    private static void send(HttpExchange exchange, int status, Map<String, Object> body) throws IOException {
        byte[] bytes = body == null ? new byte[0] : JSON.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
