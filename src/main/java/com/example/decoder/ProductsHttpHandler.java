package com.example.decoder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Optional;


public class ProductsHttpHandler implements HttpHandler {

    private final ProductService service;
    private final ObjectMapper objectMapper;

    public ProductsHttpHandler(ProductService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            switch (method) {
                case "GET" -> handleGet(exchange, path);
                case "PUT" -> handlePut(exchange, path);
                case "POST" -> handlePost(exchange, path);
                case "DELETE" -> handleDelete(exchange, path);
                default -> LoginHandler.sendResponse(exchange, 405, null);
            }
        } catch (IllegalArgumentException e) {
            LoginHandler.sendResponse(exchange, 400, null);
        } catch (JsonProcessingException e) {
            LoginHandler.sendResponse(exchange, 400, null);
        }
    }

    private void handleGet(HttpExchange exchange, String path) throws IOException {
        int id = extractId(path);

        Optional<Product> product = service.read(id);
        if (product.isEmpty()) {
            LoginHandler.sendResponse(exchange, 404, null);
            return;
        }

        byte[] bytes = objectMapper.writeValueAsBytes(product.get());
        LoginHandler.sendResponse(exchange, 200, bytes);
    }

    private void handlePut(HttpExchange exchange, String path) throws IOException {
        if (!"/products".equals(stripTrailingSlash(path))) {
            LoginHandler.sendResponse(exchange, 400, null);
            return;
        }

        Product incoming = objectMapper.readValue(exchange.getRequestBody(), Product.class);
        if (incoming.getName() == null || incoming.getName().isBlank()) {
            LoginHandler.sendResponse(exchange, 400, null);
            return;
        }

        boolean nameTaken = service.search(new ProductFilter().setName(incoming.getName()))
                .stream()
                .anyMatch(p -> p.getName().equalsIgnoreCase(incoming.getName()));

        if (nameTaken) {
            LoginHandler.sendResponse(exchange, 409, null);
            return;
        }

        Product created = service.create(incoming);
        byte[] bytes = objectMapper.writeValueAsBytes(created);
        LoginHandler.sendResponse(exchange, 201, bytes);
    }

    private void handlePost(HttpExchange exchange, String path) throws IOException {
        int id = extractId(path);

        if (service.read(id).isEmpty()) {
            LoginHandler.sendResponse(exchange, 404, null);
            return;
        }

        Product incoming = objectMapper.readValue(exchange.getRequestBody(), Product.class);
        incoming.setId(id);

        boolean updated = service.update(incoming);
        if (!updated) {
            LoginHandler.sendResponse(exchange, 404, null);
            return;
        }

        byte[] bytes = objectMapper.writeValueAsBytes(incoming);
        LoginHandler.sendResponse(exchange, 200, bytes);
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        int id = extractId(path);

        boolean deleted = service.delete(id);
        if (!deleted) {
            LoginHandler.sendResponse(exchange, 404, null);
            return;
        }

        LoginHandler.sendResponse(exchange, 204, null);
    }

    private int extractId(String path) {
        String stripped = stripTrailingSlash(path);
        String[] segments = stripped.split("/");

        if (segments.length != 3) {
            throw new IllegalArgumentException("Expected /products/{id}, got: " + path);
        }

        return Integer.parseInt(segments[2]);
    }

    private String stripTrailingSlash(String path) {
        if (path.length() > 1 && path.endsWith("/")) {
            return path.substring(0, path.length() - 1);
        }
        return path;
    }
}
