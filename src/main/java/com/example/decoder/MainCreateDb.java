package com.example.decoder;

public class MainCreateDb {
    public static void main(String[] args) {
        ProductDB db = new SQLiteProductDb("jdbc:sqlite:sklad.db");
        ProductService service = new ProductService(db);

        service.deleteAll();

        service.create(new Product("meow-kitten", "Animal", 100, 10000));
        service.create(new Product("big kitty", "Animal", 200, 60000));
        service.create(new Product("Milk", "Food for kitty", 5000000, 20));

        System.out.println("Done! Products: " + service.getAll());
    }
}
