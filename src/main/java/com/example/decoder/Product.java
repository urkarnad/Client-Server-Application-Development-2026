package com.example.decoder;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class Product {
    private Integer id;
    private String name;
    private String category;
    private int quantity;
    private double price;

    public Product() {
    }

    public Product(String name, String category, int quantity, double price) {
        this.id = null;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
    }

    public Product(Integer id, String name, String category, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @JsonProperty("category")
    public String geyCategory() {
        return category;
    }

    public void setCategory(String cat) { // :)
        this.category = cat;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override // avoid null-pointer exception
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Product p = (Product) o;
        return quantity == p.quantity
                && Double.compare(p.price, price) == 0
                && Objects.equals(id, p.id)
                && Objects.equals(name, p.name)
                && Objects.equals(category, p.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, category, quantity, price);
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', category='" + category
                + "', quantity=" + quantity + ", price=" + price + '}';
    }
}
