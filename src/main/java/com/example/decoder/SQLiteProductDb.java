package com.example.decoder;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class SQLiteProductDb implements ProductDB{
    private final Connection connection;

    public SQLiteProductDb(String dbURL) {
        try {
            this.connection = DriverManager.getConnection(dbURL);
        } catch (SQLException e) {
            throw new RuntimeException("Cannot connect to my meowmeow-SQLite database. " + e);
        }
        init();
    }

    @Override
    public int insert(Product product) {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO products(name, category, quantity, price) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.geyCategory());
            ps.setInt(3, product.getQuantity());
            ps.setDouble(4, product.getPrice());

            int inserted = ps.executeUpdate();
            if (inserted < 1) throw new RuntimeException("Insert failed...");

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            } throw new RuntimeException("Insert failed: no generated key");
        } catch (SQLException e) {
            throw new RuntimeException("Cannot insert product " + product, e);
        }
    }

    @Override
    public int count() {
        try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM products");
                    ResultSet rs = ps.executeQuery()) {
            if (rs.next()){
                return rs.getInt(1);
            }
            else {
                return 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Cannot count products " + e);
        }
    }

    @Override
    public List<Product> getAll() {
        try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM products");
        ResultSet rs = ps.executeQuery()) {
            List<Product> list = new ArrayList<>();

            while (rs.next()) {
                list.add(mapRow(rs));
            }

            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Cannot get products " + e);
        }
    }

    @Override
    public Optional<Product> getById(int id) {
        try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Cannot get products by id: " + id, e);
        }
    }

    @Override
    public boolean update(Product product) {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE products SET name=?, category=?, quantity=?, price=? WHERE id=?")) {
            ps.setString(1, product.getName());
            ps.setString(2, product.geyCategory());
            ps.setInt(3, product.getQuantity());
            ps.setDouble(4, product.getPrice());
            ps.setInt(5, product.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Can't update product: " + product, e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete product id: " + id, e);
        }
    }

    @Override
    public List<Product> search(ProductFilter filter) {
        List<Object[]> conditions = new ArrayList<>();

        Stream.of(
                filter.getName() != null ? new Object[]{"name LIKE ?", "%" + filter.getName() + "%"} : null,
                filter.getCategory() != null ? new Object[]{"category = ?", filter.getCategory()} : null,
                filter.getMinQuantity() != null ? new Object[]{"quantity >= ?", filter.getMinQuantity()} : null,
                filter.getMaxQuantity() != null ? new Object[]{"quantity <= ?", filter.getMaxQuantity()} : null,
                filter.getMinPrice() != null ? new Object[]{"price >= ?", filter.getMinPrice()} : null,
                filter.getMaxPrice() != null ? new Object[]{"price <= ?", filter.getMaxPrice()} : null
        ).filter(c -> c != null).forEach(conditions::add);

        StringBuilder sql = new StringBuilder("SELECT * FROM products");

        if (!conditions.isEmpty()) {
            sql.append(" WHERE ");

            for (int i = 0; i < conditions.size(); i++) {
                if (i > 0) {
                    sql.append(" AND ");
                }
                sql.append(conditions.get(i)[0]);
            }
        }
        sql.append(" ORDER BY id LIMIT ? OFFSET ?");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            int idx = 1;

            for (Object[] condition : conditions) {
                ps.setObject(idx++, condition[1]);
            }

            ps.setInt(idx++, filter.getPageSize());
            ps.setInt(idx, filter.getPage() * filter.getPageSize());

            try (ResultSet rs = ps.executeQuery()) {
                List<Product> result = new ArrayList<>();

                while (rs.next()) {
                    result.add(mapRow(rs));
                }

                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Cannot search products " + e);
        }
    }

    @Override
    public int deleteAll() {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM products")) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete all products " + e);
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getInt("quantity"),
                rs.getDouble("price")
        );
    }


    private void init() {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id       INTEGER PRIMARY KEY AUTOINCREMENT,
                    name     TEXT    NOT NULL,
                    category TEXT    NOT NULL,
                    quantity INTEGER NOT NULL,
                    price    REAL    NOT NULL
                )
                """);
        } catch (SQLException e) {
            throw new RuntimeException("Exception while DB init", e);
        }
    }
}
