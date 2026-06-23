package com.example.decoder;

import java.util.List;


public class Json {

    public static String toJson(Product p) {
        return String.format(
                "{\"id\":%d,\"name\":\"%s\",\"category\":\"%s\",\"quantity\":%d,\"price\":%.2f}",
                p.getId(), esc(p.getName()), esc(p.geyCategory()), p.getQuantity(), p.getPrice()
        );
    }

    public static String toJsonList(List<Product> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(toJson(list.get(i)));
            if (i < list.size() - 1) {
                sb.append(",");
            }
        }
        return sb.append("]").toString();
    }

    public static String error(String msg) {
        return "{\"error\":\"" + esc(msg) + "\"}";
    }

    public static Product parseProduct(String json) {
        String idStr = extract(json, "id");
        Integer id = idStr != null ? Integer.parseInt(idStr) : null;
        String name = extract(json, "name");
        String category = extract(json, "category");
        String qty = extract(json, "quantity");
        String price = extract(json, "price");
        return new Product(id, name, category, qty != null ? Integer.parseInt(qty) : 0, price != null ? Double.parseDouble(price) : 0.0
        );
    }

    public static ProductFilter parseFilter(String json) {
        ProductFilter f = new ProductFilter();
        String name = extract(json, "name");
        String category = extract(json, "category");
        String minQty = extract(json, "minQuantity");
        String maxQty = extract(json, "maxQuantity");
        String minPrice = extract(json, "minPrice");
        String maxPrice = extract(json, "maxPrice");
        String page = extract(json, "page");
        String pageSize = extract(json, "pageSize");
        if (name != null) f.setName(name);
        if (category != null) f.setCategory(category);
        if (minQty != null) f.setMinQuantity(Integer.parseInt(minQty));
        if (maxQty != null) f.setMaxQuantity(Integer.parseInt(maxQty));
        if (minPrice != null) f.setMinPrice(Double.parseDouble(minPrice));
        if (maxPrice != null) f.setMaxPrice(Double.parseDouble(maxPrice));
        if (page != null) f.setPage(Integer.parseInt(page));
        if (pageSize != null) f.setPageSize(Integer.parseInt(pageSize));
        return f;
    }

    public static int parseInt(String json, String key) {
        String val = extract(json, key);
        if (val == null) throw new IllegalArgumentException("missing: " + key);
        return Integer.parseInt(val.trim());
    }

    static String extract(String json, String key) {
        String token = "\"" + key + "\"";
        int ki = json.indexOf(token);

        if (ki == -1) {
            return null;
        }

        int colon = json.indexOf(':', ki + token.length());

        if (colon == -1) {
            return null;
        }

        int start = colon + 1;

        while (start < json.length() && json.charAt(start) == ' ') {
            start++;
        }

        if (json.charAt(start) == '"') {
            int end = json.indexOf('"', start + 1);
            return json.substring(start + 1, end);
        }
        int end = start;

        while (end < json.length() && ",}\n".indexOf(json.charAt(end)) == -1) {
            end++;
        }

        return json.substring(start, end).trim();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
