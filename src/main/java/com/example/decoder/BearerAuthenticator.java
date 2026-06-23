package com.example.decoder;

import com.sun.net.httpserver.Authenticator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpPrincipal;

import java.util.List;


public class BearerAuthenticator extends Authenticator {

    private final JwtUtil jwtUtil;

    public BearerAuthenticator(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Result authenticate(HttpExchange exchange) {
        List<String> values = exchange.getRequestHeaders().get("Authorization");

        if (values == null || values.isEmpty()) {
            return new Failure(401);
        }

        String[] parts = values.get(0).split(" ");
        if (parts.length != 2 || !parts[0].equals("Bearer")) {
            return new Failure(401);
        }

        String username = jwtUtil.validateJWT(parts[1]);

        if (username == null) {
            return new Failure(401);
        }

        return new Success(new HttpPrincipal(username, "ROLE_USER"));
    }
}
