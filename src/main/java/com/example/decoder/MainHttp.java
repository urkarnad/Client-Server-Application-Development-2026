package com.example.decoder;

public class MainHttp {
    public static void main(String[] args) throws Exception {
        ProductDB db = new SQLiteProductDb("jdbc:sqlite:sklad.db");
        ProductService service = new ProductService(db);

        StoreServerHttp server = new StoreServerHttp(8282, service);
        server.start();

        System.out.println("HTTP server started on port " + server.getPort());
    }
}
