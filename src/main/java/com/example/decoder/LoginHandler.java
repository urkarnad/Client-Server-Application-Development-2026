package com.example.decoder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;


public class LoginHandler implements HttpHandler {

    private static final String VALID_USERNAME = "Dora";
    private static final String VALID_PASSWORD = "meow";

    private final ObjectMapper objectMapper;
    private final JwtUtil jwtUtil;

    public LoginHandler(ObjectMapper objectMapper, JwtUtil jwtUtil) {
        this.objectMapper = objectMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, null);
            return;
        }

        Credentials cred;
        try {
            cred = objectMapper.readValue(exchange.getRequestBody(), Credentials.class);
        } catch (IOException e) {
            sendResponse(exchange, 400, null);
            return;
        }

        if (cred.username() == null || cred.password() == null) {
            sendResponse(exchange, 400, null);
            return;
        }

        if (VALID_USERNAME.equals(cred.username()) && VALID_PASSWORD.equals(cred.password())) {
            TokenResponse response = new TokenResponse(jwtUtil.generateToken(cred.username()));
            byte[] bytes = objectMapper.writeValueAsBytes(response);
            sendResponse(exchange, 200, bytes);
        } else {
            sendResponse(exchange, 403, null);
        }
    }


    static void sendResponse(HttpExchange exchange, int statusCode, byte[] body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json");

        if (body == null || body.length == 0) {
            exchange.sendResponseHeaders(statusCode, -1);
            exchange.close();
            return;
        }

        exchange.sendResponseHeaders(statusCode, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }
}
