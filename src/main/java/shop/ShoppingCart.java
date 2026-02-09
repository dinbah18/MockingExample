package shop;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {
    private Map<String, Double> items = new HashMap<>();
    private double discountPercentage = 0;

    public void addItem(String name, double price) {
        items.put(name, items.getOrDefault(name, 0.0) + price);
    }

    public void removeItem(String name) {
        items.remove(name);
    }

    public void applyDiscount(double percentage) {
        // Kantfall: Rabatt ska vara mellan 0 och 100
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Rabatt måste vara mellan 0 och 100");
        }
        this.discountPercentage = percentage;
    }

    public double getTotalPrice() {
        double total = items.values().stream().mapToDouble(Double::doubleValue).sum();
        return total * (1 - (discountPercentage / 100));
    }
}