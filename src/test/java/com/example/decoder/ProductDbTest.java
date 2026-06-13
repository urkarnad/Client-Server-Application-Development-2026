package com.example.decoder;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class ProductDbTest {

    private ProductDB db;
    private ProductService service;

    @Before
    public void setup() {
        db = new SQLiteProductDb("jdbc:sqlite::memory:");
        service = new ProductService(db);
        db.deleteAll();
    }

    @Test
    public void insert_shouldReturnGeneratedId() {
        int id = db.insert(new Product("Apple", "Fruit", 100, 1.5));
        assertTrue("id має бути > 0", id > 0);
    }

    @Test
    public void count_afterTwoInserts_shouldBeTwo() {
        db.insert(new Product("Apple",  "Fruit", 100, 1.5));
        db.insert(new Product("Banana", "Fruit",  50, 0.9));
        assertEquals(2, db.count());
    }

    @Test
    public void getById_existing_shouldReturnProduct() {
        int id = db.insert(new Product("Apple", "Fruit", 100, 1.5));
        Optional<Product> found = db.getById(id);
        assertTrue(found.isPresent());
        assertEquals("Apple", found.get().getName());
        assertEquals("Fruit", found.get().geyCategory());
    }

    @Test
    public void getById_nonExisting_shouldReturnEmpty() {

        assertTrue(db.getById(999).isEmpty());
    }

    @Test
    public void getAll_shouldReturnAllInserted() {
        db.insert(new Product("Apple",  "Fruit",  100, 1.5));
        db.insert(new Product("Carrot", "Veggie", 200, 0.5));
        assertEquals(2, db.getAll().size());
    }

    @Test
    public void update_existing_shouldModifyProduct() {
        int id = db.insert(new Product("Apple", "Fruit", 100, 1.5));
        assertTrue(db.update(new Product(id, "Apple Premium", "Fruit", 80, 2.0)));
        Product p = db.getById(id).orElseThrow();
        assertEquals("Apple Premium", p.getName());
        assertEquals(80, p.getQuantity());
        assertEquals(2.0, p.getPrice(), 0.001);
    }

    @Test
    public void update_nonExisting_shouldReturnFalse() {
        assertFalse(db.update(new Product(999, "Ghost", "None", 0, 0.0)));
    }

    @Test
    public void delete_existing_shouldRemoveProduct() {
        int id = db.insert(new Product("Apple", "Fruit", 100, 1.5));
        assertTrue(db.delete(id));
        assertTrue(db.getById(id).isEmpty());
    }

    @Test
    public void delete_nonExisting_shouldReturnFalse() {

        assertFalse(db.delete(999));
    }

    @Test
    public void search_byCategory_shouldReturnOnlyMatching() {
        db.insert(new Product("Apple",  "Fruit",  100, 1.5));
        db.insert(new Product("Banana", "Fruit",   50, 0.9));
        db.insert(new Product("Carrot", "Veggie", 200, 0.5));

        List<Product> fruits = db.search(new ProductFilter().setCategory("Fruit"));
        assertEquals(2, fruits.size());
        assertTrue(fruits.stream().allMatch(p -> p.geyCategory().equals("Fruit")));
    }

    @Test
    public void search_byNameSubstring_shouldReturnMatching() {
        db.insert(new Product("Apple Juice", "Drink",  30, 2.0));
        db.insert(new Product("Apple",       "Fruit", 100, 1.5));
        db.insert(new Product("Banana",      "Fruit",  50, 0.9));

        List<Product> apples = db.search(new ProductFilter().setName("Apple"));
        assertEquals(2, apples.size());
    }

    @Test
    public void search_byMinPrice_shouldReturnExpensive() {
        db.insert(new Product("Cheap",     "A", 100, 1.0));
        db.insert(new Product("Medium",    "A", 100, 5.0));
        db.insert(new Product("Expensive", "A", 100, 10.0));

        List<Product> result = db.search(new ProductFilter().setMinPrice(5.0));
        assertEquals(2, result.size());
    }

    @Test
    public void search_byPriceRange_shouldReturnInRange() {
        db.insert(new Product("Cheap",     "A", 100, 1.0));
        db.insert(new Product("Medium",    "A", 100, 5.0));
        db.insert(new Product("Expensive", "A", 100, 10.0));

        List<Product> mid = db.search(new ProductFilter().setMinPrice(2.0).setMaxPrice(7.0));
        assertEquals(1, mid.size());
        assertEquals("Medium", mid.get(0).getName());
    }

    @Test
    public void search_byQuantityRange_shouldWork() {
        db.insert(new Product("Few",  "A",  10, 1.0));
        db.insert(new Product("Mid",  "A",  50, 1.0));
        db.insert(new Product("Many", "A", 200, 1.0));

        List<Product> result = db.search(new ProductFilter().setMinQuantity(20).setMaxQuantity(100));
        assertEquals(1, result.size());
        assertEquals("Mid", result.get(0).getName());
    }

    @Test
    public void search_multipleCombinedFilters_shouldApplyAll() {
        db.insert(new Product("Apple",  "Fruit",  100, 1.5));
        db.insert(new Product("Banana", "Fruit",   50, 0.9));
        db.insert(new Product("Carrot", "Veggie", 200, 0.5));
        db.insert(new Product("Mango",  "Fruit",   20, 3.0));

        List<Product> result = db.search(new ProductFilter()
                .setCategory("Fruit")
                .setMinPrice(1.0)
                .setMinQuantity(30));
        assertEquals(1, result.size());
        assertEquals("Apple", result.get(0).getName());
    }

    @Test
    public void search_noFilters_shouldSupportPagination() {
        for (int i = 1; i <= 15; i++) {
            db.insert(new Product("Product" + i, "Cat", 10, 1.0));
        }
        List<Product> page0 = db.search(new ProductFilter().setPage(0).setPageSize(10));
        List<Product> page1 = db.search(new ProductFilter().setPage(1).setPageSize(10));

        assertEquals(10, page0.size());
        assertEquals(5,  page1.size());
    }

    @Test
    public void processor_create_shouldReturnJsonWithId() {
        var inQ  = new java.util.concurrent.ArrayBlockingQueue<Packet>(10);
        var outQ = new java.util.concurrent.ArrayBlockingQueue<Packet>(10);
        Processor p = new Processor(inQ, outQ, service);

        String json = "{\"name\":\"Apple\",\"category\":\"Fruit\",\"quantity\":100,\"price\":1.5}";
        Packet response = p.process(new Packet((byte)1, 1L, new Message(Processor.CREATE, 42, json)));

        assertTrue(response.bMsg.message.contains("\"id\""));
        assertTrue(response.bMsg.message.contains("Apple"));
    }

    @Test
    public void processor_readNonExisting_shouldReturnError() {
        var inQ  = new java.util.concurrent.ArrayBlockingQueue<Packet>(10);
        var outQ = new java.util.concurrent.ArrayBlockingQueue<Packet>(10);
        Processor p = new Processor(inQ, outQ, service);

        Packet response = p.process(new Packet((byte)1, 2L, new Message(Processor.READ, 42, "{\"id\":999}")));
        assertTrue(response.bMsg.message.contains("error"));
    }

    @Test
    public void processor_search_shouldReturnJsonArray() {
        db.insert(new Product("Apple",  "Fruit",  100, 1.5));
        db.insert(new Product("Carrot", "Veggie",  50, 0.5));

        var inQ  = new java.util.concurrent.ArrayBlockingQueue<Packet>(10);
        var outQ = new java.util.concurrent.ArrayBlockingQueue<Packet>(10);
        Processor p = new Processor(inQ, outQ, service);

        Packet response = p.process(new Packet((byte)1, 3L, new Message(Processor.SEARCH, 42, "{\"category\":\"Fruit\"}")));
        assertTrue(response.bMsg.message.startsWith("["));
        assertTrue(response.bMsg.message.contains("Apple"));
        assertFalse(response.bMsg.message.contains("Carrot"));
    }

    @Test
    public void processor_delete_shouldRemoveAndReturnStatus() {
        int id = db.insert(new Product("Apple", "Fruit", 100, 1.5));

        var inQ  = new java.util.concurrent.ArrayBlockingQueue<Packet>(10);
        var outQ = new java.util.concurrent.ArrayBlockingQueue<Packet>(10);
        Processor p = new Processor(inQ, outQ, service);

        Packet response = p.process(new Packet((byte)1, 4L, new Message(Processor.DELETE, 42, "{\"id\":" + id + "}")));
        assertTrue(response.bMsg.message.contains("deleted"));
        assertTrue(db.getById(id).isEmpty());
    }
}
