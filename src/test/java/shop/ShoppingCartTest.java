package shop;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

public class ShoppingCartTest {

    @Test
    void addingItemShouldIncreaseTotalPrice() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 10.0);
        cart.addItem("Banana", 5.0);
        assertThat(cart.getTotalPrice()).isEqualTo(15.0);
    }

    @Test
    void removingItemShouldDecreaseTotalPrice() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 10.0);
        cart.removeItem("Apple");
        assertThat(cart.getTotalPrice()).isEqualTo(0.0);
    }

    @Test
    void addingSameItemTwiceShouldIncreaseQuantityAndPrice() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 10.0);
        cart.addItem("Apple", 10.0);
        assertThat(cart.getTotalPrice()).isEqualTo(20.0);
    }

    @Test
    void applyDiscountShouldReduceTotalPrice() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Laptop", 1000.0);
        cart.applyDiscount(10);
        assertThat(cart.getTotalPrice()).isEqualTo(900.0);
    }

    // --- KANT-TESTER (Edge Cases) ---

    @Test
    void removingNonExistingItemShouldNotFail() {
        ShoppingCart cart = new ShoppingCart();
        // Att ta bort något som inte finns ska inte krascha programmet
        assertThatCode(() -> cart.removeItem("GhostItem")).doesNotThrowAnyException();
    }

    @Test
    void invalidDiscountShouldThrowException() {
        ShoppingCart cart = new ShoppingCart();
        // En rabatt på 150% eller -10% är orimlig och ska kasta fel
        assertThatThrownBy(() -> cart.applyDiscount(110))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> cart.applyDiscount(-5))
                .isInstanceOf(IllegalArgumentException.class);
    }
}