package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 2 - Structural Testing and Code Coverage (Chapter 3)
 *
 * <p>Target class: {@link ShoppingCart}
 */
class ShoppingCartStructuralTest {

    private ShoppingCart cart;
    private Product apple;
    private Product banana;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
        apple = new Product("P001", "Apple", 1.50, 100);
        banana = new Product("P002", "Banana", 0.80, 50);
    }

    /** Covers the empty cart branch in total and itemCount. */
    @Test
    void newCartHasNoItemsAndZeroTotal() {
        assertThat(cart.itemCount()).isZero();
        assertThat(cart.total()).isEqualTo(0.0);
        assertThat(cart.getItems()).isEmpty();
    }

    /** Covers addItem when the product is not already in the cart. */
    @Test
    void addItemAddsNewProductLine() {
        cart.addItem(apple, 2);

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(3.0);
        assertThat(cart.getItems().get(0).getProduct()).isEqualTo(apple);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(2);
    }

    /** Covers addItem when the same product is already in the cart. */
    @Test
    void addItemCombinesQuantityForExistingProduct() {
        cart.addItem(apple, 2);
        cart.addItem(apple, 3);

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
        assertThat(cart.total()).isEqualTo(7.5);
    }

    /** Covers addItem when a different product creates a second cart line. */
    @Test
    void addItemWithDifferentProductCreatesSecondLine() {
        cart.addItem(apple, 1);
        cart.addItem(banana, 4);

        assertThat(cart.itemCount()).isEqualTo(2);
        assertThat(cart.total()).isEqualTo(4.7);
    }

    /** Covers removeItem when the product exists. */
    @Test
    void removeItemDeletesExistingProduct() {
        cart.addItem(apple, 2);
        cart.addItem(banana, 1);

        cart.removeItem("P001");

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.getItems().get(0).getProduct()).isEqualTo(banana);
    }

    /** Covers removeItem when the product is not found. */
    @Test
    void removeItemDoesNothingWhenProductIsMissing() {
        cart.addItem(apple, 2);

        cart.removeItem("missing");

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(3.0);
    }

    /** Covers updateQuantity when the product exists. */
    @Test
    void updateQuantityChangesExistingLine() {
        cart.addItem(apple, 2);

        cart.updateQuantity("P001", 5);

        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
        assertThat(cart.total()).isEqualTo(7.5);
    }

    /** Covers updateQuantity when the new quantity is invalid. */
    @Test
    void updateQuantityRejectsZeroOrNegativeQuantity() {
        cart.addItem(apple, 2);

        assertThatThrownBy(() -> cart.updateQuantity("P001", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity");
    }

    /** Covers updateQuantity when the product id is not in the cart. */
    @Test
    void updateQuantityRejectsMissingProduct() {
        cart.addItem(apple, 2);

        assertThatThrownBy(() -> cart.updateQuantity("missing", 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");
    }

    /** Covers applyDiscount with a zero discount. */
    @Test
    void applyDiscountWithZeroReturnsRawTotal() {
        cart.addItem(apple, 2);

        assertThat(cart.applyDiscount(0.0)).isEqualTo(3.0);
    }

    /** Covers applyDiscount with a positive discount. */
    @Test
    void applyDiscountWithPositiveRateReturnsLowerTotal() {
        cart.addItem(apple, 2);
        cart.addItem(banana, 5);

        assertThat(cart.applyDiscount(10.0)).isCloseTo(6.3, within(0.001));
    }

    /** Covers clear after the cart has items. */
    @Test
    void clearRemovesAllItems() {
        cart.addItem(apple, 1);
        cart.addItem(banana, 1);

        cart.clear();

        assertThat(cart.itemCount()).isZero();
        assertThat(cart.total()).isEqualTo(0.0);
    }

    /** Covers the simple text representation branch-free method. */
    @Test
    void toStringIncludesItemCountAndTotal() {
        cart.addItem(apple, 2);

        assertThat(cart.toString()).contains("items=1", "total=");
    }
}
