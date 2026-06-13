package com.example.decoder;

public class ProductFilter {
    private String name;
    private String category;
    private Integer minQuantity;
    private Integer maxQuantity;
    private Double minPrice;
    private Double maxPrice;
    private int page = 0;
    private int pageSize = 10;

    public ProductFilter() {}

    public String getName() {
        return name;
    }

    public ProductFilter setName(String name) {
        this.name = name; return this;
    }

    public String getCategory() {
        return category;
    }

    public ProductFilter setCategory(String category) {
        this.category = category;
        return this;
    }

    public Integer getMinQuantity() {
        return minQuantity;
    }

    public ProductFilter setMinQuantity(Integer val) {
        this.minQuantity = val;
        return this;
    }

    public Integer getMaxQuantity() {
        return maxQuantity;
    }

    public ProductFilter setMaxQuantity(Integer val) {
        this.maxQuantity = val;
        return this;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public ProductFilter setMinPrice(Double val) {
        this.minPrice = val;
        return this;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public ProductFilter setMaxPrice(Double val) {
        this.maxPrice = val;
        return this;
    }

    public int getPage() {
        return page;
    }

    public ProductFilter setPage(int page) {
        this.page = page;
        return this;
    }

    public int getPageSize() {
        return pageSize;
    }

    public ProductFilter setPageSize(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }
}
