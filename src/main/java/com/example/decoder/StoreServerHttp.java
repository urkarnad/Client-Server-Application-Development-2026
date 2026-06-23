package com.example.decoder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;


public class StoreServerHttp {

    private final HttpServer server;

    public StoreServerHttp(int port, ProductService productService) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);

        ObjectMapper objectMapper = new ObjectMapper();
        JwtUtil jwtUtil = new JwtUtil();
        BearerAuthenticator authenticator = new BearerAuthenticator(jwtUtil);

        server.createContext("/login", new LoginHandler(objectMapper, jwtUtil));

        server.createContext("/products", new ProductsHttpHandler(productService, objectMapper))
                .setAuthenticator(authenticator);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    public int getPort() {
        return server.getAddress().getPort();
    }
}
