package com.example.decoder;

import java.util.List;
import java.util.Optional;

public class ProductService {

    private final ProductDB db;

    public ProductService(ProductDB db) {

        this.db = db;
    }

    public Product create(Product product) {
        int id = db.insert(product);
        product.setId(id);
        return product;
    }

    public Optional<Product> read(int id) {
        return db.getById(id);
    }

    public List<Product> getAll() {
        return db.getAll();
    }

    public boolean update(Product product) {
        return db.update(product);
    }

    public boolean delete(int id) {
        return db.delete(id);
    }

    public List<Product> search(ProductFilter filter) {
        return db.search(filter);
    }

    public int count() {
        return db.count();
    }

    public void deleteAll(){
        db.deleteAll();
    }
}
