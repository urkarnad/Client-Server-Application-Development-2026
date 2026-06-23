package com.example.decoder;

import java.util.List;
import java.util.Optional;

public interface ProductDB {
    int insert(Product product);
    int count();
    List<Product> getAll();
    Optional<Product> getById(int id);
    boolean update(Product product);
    boolean delete(int id);
    List<Product> search(ProductFilter filter);
    int deleteAll();
}
