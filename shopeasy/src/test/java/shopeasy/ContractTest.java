package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 3 - Design by Contract (Chapter 4)
 */
class ContractTest {

    private ShoppingCart cart;
    private PriceCalculator calculator;
    private Product product;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
        calculator = new PriceCalculator();
        product = new Product("P001", "Widget", 10.0, 50);
    }

    /** Valid addItem input should satisfy pre-conditions and post-conditions. */
    @Test
    void addItemWithValidInputDoesNotViolateContract() {
        assertThatCode(() -> cart.addItem(product, 3)).doesNotThrowAnyException();
        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(30.0);
    }

    /** Null product violates the addItem pre-condition. */
    @Test
    void addItemWithNullProductViolatesPreCondition() {
        assertThatThrownBy(() -> cart.addItem(null, 1))
                .isInstanceOf(AssertionError.class);
    }

    /** Zero quantity violates the addItem pre-condition. */
    @Test
    void addItemWithZeroQuantityViolatesPreCondition() {
        assertThatThrownBy(() -> cart.addItem(product, 0))
                .isInstanceOf(AssertionError.class);
    }

    /** Negative quantity violates the addItem pre-condition. */
    @Test
    void addItemWithNegativeQuantityViolatesPreCondition() {
        assertThatThrownBy(() -> cart.addItem(product, -2))
                .isInstanceOf(AssertionError.class);
    }

    /** Adding the same product again should keep the invariant true. */
    @Test
    void addItemForExistingProductKeepsCartInvariant() {
        cart.addItem(product, 1);

        assertThatCode(() -> cart.addItem(product, 2)).doesNotThrowAnyException();
        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(30.0);
    }

    /** Valid discount rates should satisfy the applyDiscount contract. */
    @Test
    void applyDiscountWithValidRateDoesNotViolateContract() {
        cart.addItem(product, 4);

        assertThatCode(() -> cart.applyDiscount(25.0)).doesNotThrowAnyException();
        assertThat(cart.applyDiscount(25.0)).isEqualTo(30.0);
    }

    /** Discount below 0 violates the applyDiscount pre-condition. */
    @Test
    void applyDiscountBelowZeroViolatesPreCondition() {
        assertThatThrownBy(() -> cart.applyDiscount(-0.1))
                .isInstanceOf(AssertionError.class);
    }

    /** Discount above 100 violates the applyDiscount pre-condition. */
    @Test
    void applyDiscountAboveHundredViolatesPreCondition() {
        assertThatThrownBy(() -> cart.applyDiscount(100.1))
                .isInstanceOf(AssertionError.class);
    }

    /** Valid calculator input should satisfy all calculate contracts. */
    @Test
    void calculateWithValidInputDoesNotViolateContract() {
        assertThatCode(() -> calculator.calculate(100.0, 10.0, 20.0))
                .doesNotThrowAnyException();
        assertThat(calculator.calculate(100.0, 10.0, 20.0)).isEqualTo(108.0);
    }

    /** Negative base price violates the calculate pre-condition. */
    @Test
    void calculateWithNegativeBaseViolatesPreCondition() {
        assertThatThrownBy(() -> calculator.calculate(-1.0, 0.0, 0.0))
                .isInstanceOf(AssertionError.class);
    }

    /** Discount below 0 violates the calculate pre-condition. */
    @Test
    void calculateWithNegativeDiscountViolatesPreCondition() {
        assertThatThrownBy(() -> calculator.calculate(100.0, -0.1, 0.0))
                .isInstanceOf(AssertionError.class);
    }

    /** Discount above 100 violates the calculate pre-condition. */
    @Test
    void calculateWithDiscountAboveHundredViolatesPreCondition() {
        assertThatThrownBy(() -> calculator.calculate(100.0, 100.1, 0.0))
                .isInstanceOf(AssertionError.class);
    }

    /** Tax below 0 violates the calculate pre-condition. */
    @Test
    void calculateWithNegativeTaxViolatesPreCondition() {
        assertThatThrownBy(() -> calculator.calculate(100.0, 0.0, -0.1))
                .isInstanceOf(AssertionError.class);
    }

    /** Tax above 100 violates the calculate pre-condition. */
    @Test
    void calculateWithTaxAboveHundredViolatesPreCondition() {
        assertThatThrownBy(() -> calculator.calculate(100.0, 0.0, 100.1))
                .isInstanceOf(AssertionError.class);
    }
}
