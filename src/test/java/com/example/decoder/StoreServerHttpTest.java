package com.example.decoder;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import static org.junit.Assert.*;


public class StoreServerHttpTest {

    private StoreServerHttp server;
    private HttpClient client;
    private ObjectMapper objectMapper;
    private String baseUrl;
    private String authToken;

    @Before
    public void setUp() throws IOException, InterruptedException {
        ProductDB db = new SQLiteProductDb("jdbc:sqlite:file::memory:?cache=shared");
        ProductService service = new ProductService(db);

        server = new StoreServerHttp(0, service);
        server.start();

        client = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
        baseUrl = "http://localhost:" + server.getPort();

        authToken = login("Masha", "1234");
    }

    @After
    public void tearDown() {
        server.stop();
    }


    @Test
    public void login_validCredentials_returnsToken() throws IOException, InterruptedException {
        HttpResponse<String> response = post("/login", Map.of("username", "Masha", "password", "1234"), null);

        assertEquals(200, response.statusCode());
        TokenResponse token = objectMapper.readValue(response.body(), TokenResponse.class);
        assertNotNull(token.token());
        assertFalse(token.token().isBlank());
    }

    @Test
    public void login_invalidPassword_returns403() throws IOException, InterruptedException {
        HttpResponse<String> response = post("/login", Map.of("username", "Masha", "password", "wrong"), null);

        assertEquals(403, response.statusCode());
    }

    @Test
    public void login_unknownUser_returns403() throws IOException, InterruptedException {
        HttpResponse<String> response = post("/login", Map.of("username", "Nobody", "password", "1234"), null);

        assertEquals(403, response.statusCode());
    }


    @Test
    public void products_withoutToken_returns401() throws IOException, InterruptedException {
        HttpResponse<String> response = get("/products/1", null);

        assertEquals(401, response.statusCode());
    }

    @Test
    public void products_withGarbageToken_returns401() throws IOException, InterruptedException {
        HttpResponse<String> response = get("/products/1", "not-a-real-token");

        assertEquals(401, response.statusCode());
    }


    @Test
    public void getProduct_existing_returnsProduct() throws IOException, InterruptedException {
        Product created = createProduct("Apple", "Fruit", 100, 1.5);

        HttpResponse<String> response = get("/products/" + created.getId(), authToken);

        assertEquals(200, response.statusCode());
        Product fetched = objectMapper.readValue(response.body(), Product.class);
        assertEquals("Apple", fetched.getName());
    }

    @Test
    public void getProduct_nonExisting_returns404() throws IOException, InterruptedException {
        HttpResponse<String> response = get("/products/99999", authToken);

        assertEquals(404, response.statusCode());
    }


    @Test
    public void createProduct_uniqueName_returns201() throws IOException, InterruptedException {
        HttpResponse<String> response = put("/products",
                Map.of("name", "Banana", "category", "Fruit", "quantity", 50, "price", 0.8),
                authToken);

        assertEquals(201, response.statusCode());
        Product created = objectMapper.readValue(response.body(), Product.class);
        assertNotNull(created.getId());
        assertEquals("Banana", created.getName());
    }

    @Test
    public void createProduct_duplicateName_returns409() throws IOException, InterruptedException {
        createProduct("Cherry", "Fruit", 10, 2.0);

        HttpResponse<String> response = put("/products",
                Map.of("name", "Cherry", "category", "Fruit", "quantity", 20, "price", 2.5),
                authToken);

        assertEquals(409, response.statusCode());
    }

    @Test
    public void createProduct_blankName_returns400() throws IOException, InterruptedException {
        HttpResponse<String> response = put("/products",
                Map.of("name", "", "category", "Fruit", "quantity", 10, "price", 1.0),
                authToken);

        assertEquals(400, response.statusCode());
    }


    @Test
    public void updateProduct_existing_returns200AndUpdatesFields() throws IOException, InterruptedException {
        Product created = createProduct("Mango", "Fruit", 30, 3.0);

        HttpResponse<String> response = post("/products/" + created.getId(),
                Map.of("name", "Mango", "category", "Fruit", "quantity", 999, "price", 3.0),
                authToken);

        assertEquals(200, response.statusCode());

        HttpResponse<String> getResponse = get("/products/" + created.getId(), authToken);
        Product updated = objectMapper.readValue(getResponse.body(), Product.class);
        assertEquals(999, updated.getQuantity());
    }

    @Test
    public void updateProduct_nonExisting_returns404() throws IOException, InterruptedException {
        HttpResponse<String> response = post("/products/99999",
                Map.of("name", "Ghost", "category", "Fruit", "quantity", 1, "price", 1.0),
                authToken);

        assertEquals(404, response.statusCode());
    }


    @Test
    public void deleteProduct_existing_returns204AndRemovesIt() throws IOException, InterruptedException {
        Product created = createProduct("Kiwi", "Fruit", 15, 2.2);

        HttpResponse<String> deleteResponse = delete("/products/" + created.getId(), authToken);
        assertEquals(204, deleteResponse.statusCode());

        HttpResponse<String> getResponse = get("/products/" + created.getId(), authToken);
        assertEquals(404, getResponse.statusCode());
    }

    @Test
    public void deleteProduct_nonExisting_returns404() throws IOException, InterruptedException {
        HttpResponse<String> response = delete("/products/99999", authToken);

        assertEquals(404, response.statusCode());
    }


    private String login(String username, String password) throws IOException, InterruptedException {
        HttpResponse<String> response = post("/login", Map.of("username", username, "password", password), null);
        TokenResponse token = objectMapper.readValue(response.body(), TokenResponse.class);
        return token.token();
    }

    private Product createProduct(String name, String category, int quantity, double price)
            throws IOException, InterruptedException {
        HttpResponse<String> response = put("/products",
                Map.of("name", name, "category", category, "quantity", quantity, "price", price),
                authToken);
        return objectMapper.readValue(response.body(), Product.class);
    }

    private HttpResponse<String> get(String path, String token) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(baseUrl + path)).GET();
        addAuth(builder, token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, Map<String, ?> body, String token)
            throws IOException, InterruptedException {
        String json = objectMapper.writeValueAsString(body);
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        addAuth(builder, token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> put(String path, Map<String, ?> body, String token)
            throws IOException, InterruptedException {
        String json = objectMapper.writeValueAsString(body);
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json));
        addAuth(builder, token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> delete(String path, String token) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(baseUrl + path)).DELETE();
        addAuth(builder, token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void addAuth(HttpRequest.Builder builder, String token) {
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
    }
}
