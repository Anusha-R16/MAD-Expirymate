package com.example.expirymate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Singleton DataManager for shared state management across Shopkeeper and Customer modules.
 * Pre-populated with sample grocery products for instant end-to-end functionality.
 */
public class DataManager {

    private static DataManager instance;

    private final List<Product> products = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();

    private DataManager() {
        seedSampleData();
    }

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    private void seedSampleData() {
        String defaultShopkeeper = "shopkeeper_101";

        products.add(new Product(
                "p_001",
                "Fresh Organic Whole Milk (1L)",
                80.00,
                40.0,
                48.00,
                15,
                "2025-05-18",
                defaultShopkeeper
        ));

        products.add(new Product(
                "p_002",
                "Artisan Whole Wheat Bread",
                60.00,
                50.0,
                30.00,
                8,
                "2025-05-16",
                defaultShopkeeper
        ));

        products.add(new Product(
                "p_003",
                "Greek Style Plain Yogurt (500g)",
                120.00,
                30.0,
                84.00,
                12,
                "2025-05-20",
                defaultShopkeeper
        ));

        products.add(new Product(
                "p_004",
                "Fresh Strawberries Pack (250g)",
                180.00,
                60.0,
                72.00,
                5,
                "2025-05-15",
                defaultShopkeeper
        ));

        products.add(new Product(
                "p_005",
                "Cheddar Cheese Slices (200g)",
                240.00,
                25.0,
                180.00,
                20,
                "2025-05-22",
                defaultShopkeeper
        ));
    }

    // --- Product Operations ---

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public Product getProductById(String id) {
        for (Product p : products) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public void addProduct(Product product) {
        if (product.getId() == null || product.getId().isEmpty()) {
            product.setId("p_" + UUID.randomUUID().toString().substring(0, 6));
        }
        products.add(0, product);
    }

    public boolean deleteProduct(String productId) {
        return products.removeIf(p -> p.getId().equals(productId));
    }

    public int getActiveProductsCount() {
        return products.size();
    }

    public int getNearExpiryCount() {
        // Count products with discounts >= 40% as near-expiry
        int count = 0;
        for (Product p : products) {
            if (p.getDiscount() >= 40.0) {
                count++;
            }
        }
        return count;
    }

    // --- Order Operations ---

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders);
    }

    public boolean placeOrder(String productId, String customerId, int orderQty) {
        Product product = getProductById(productId);
        if (product == null || product.getQuantity() < orderQty) {
            return false;
        }

        double totalPrice = product.getDiscountedPrice() * orderQty;

        // Deduct inventory stock
        int newQty = product.getQuantity() - orderQty;
        product.setQuantity(newQty);

        Order newOrder = new Order(
                "ord_" + UUID.randomUUID().toString().substring(0, 6),
                productId,
                product.getName(),
                customerId,
                product.getShopkeeperId(),
                orderQty,
                totalPrice,
                "PLACED",
                "Today"
        );

        orders.add(0, newOrder);
        return true;
    }
}
