package shopeasy;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 4 - Property-Based Testing (Chapter 5)
 */
class ShopEasyPropertyTest {

    private record ProductPair(Product first, Product second) {
    }

    /**
     * Property: A valid final price is never negative.
     * Bug class caught: wrong discount or tax formulas that produce negative prices.
     */
    @Property
    void finalPriceIsNeverNegative(
            @ForAll @DoubleRange(min = 0, max = 10_000) double base,
            @ForAll @DoubleRange(min = 0, max = 100) double discount,
            @ForAll @DoubleRange(min = 0, max = 100) double tax) {

        PriceCalculator calculator = new PriceCalculator();
        double result = calculator.calculate(base, discount, tax);

        assertThat(result).isGreaterThanOrEqualTo(0.0);
    }

    /**
     * Property: With 0% discount and 0% tax, the final price equals the base price.
     * Bug class caught: accidental changes to the identity case.
     */
    @Property
    void zeroDiscountAndZeroTaxReturnBasePrice(
            @ForAll @DoubleRange(min = 0, max = 10_000) double base) {

        PriceCalculator calculator = new PriceCalculator();

        assertThat(calculator.calculate(base, 0.0, 0.0)).isEqualTo(base);
    }

    /**
     * Property: A higher discount should not increase the final price.
     * Bug class caught: applying discount with the wrong sign or wrong order.
     */
    @Property
    void increasingDiscountNeverIncreasesFinalPrice(
            @ForAll @DoubleRange(min = 0, max = 10_000) double base,
            @ForAll @DoubleRange(min = 0, max = 100) double firstDiscount,
            @ForAll @DoubleRange(min = 0, max = 100) double secondDiscount,
            @ForAll @DoubleRange(min = 0, max = 100) double tax) {

        PriceCalculator calculator = new PriceCalculator();
        double lowerDiscount = Math.min(firstDiscount, secondDiscount);
        double higherDiscount = Math.max(firstDiscount, secondDiscount);

        double lowerResult = calculator.calculate(base, lowerDiscount, tax);
        double higherResult = calculator.calculate(base, higherDiscount, tax);

        assertThat(higherResult).isLessThanOrEqualTo(lowerResult);
    }

    /**
     * Property: Adding two different products in either order gives the same total.
     * Bug class caught: order-dependent cart totals or lost cart lines.
     */
    @Property
    void cartTotalDoesNotDependOnAddOrder(
            @ForAll("productPairs") ProductPair products,
            @ForAll @IntRange(min = 1, max = 20) int firstQuantity,
            @ForAll @IntRange(min = 1, max = 20) int secondQuantity) {

        ShoppingCart firstCart = new ShoppingCart();
        firstCart.addItem(products.first(), firstQuantity);
        firstCart.addItem(products.second(), secondQuantity);

        ShoppingCart secondCart = new ShoppingCart();
        secondCart.addItem(products.second(), secondQuantity);
        secondCart.addItem(products.first(), firstQuantity);

        assertThat(firstCart.total()).isCloseTo(secondCart.total(), within(0.001));
    }

    /**
     * Property: The cart total is the product price multiplied by quantity.
     * Bug class caught: subtotal mistakes and quantity update mistakes.
     */
    @Property
    void cartTotalMatchesProductPriceTimesQuantity(
            @ForAll("validProducts") Product product,
            @ForAll @IntRange(min = 1, max = 50) int quantity) {

        ShoppingCart cart = new ShoppingCart();
        cart.addItem(product, quantity);

        assertThat(cart.total()).isCloseTo(product.getUnitPrice() * quantity, within(0.001));
    }

    @Provide
    Arbitrary<Product> validProducts() {
        return Combinators.combine(
                Arbitraries.integers().between(1, 10_000),
                Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(10),
                Arbitraries.doubles().between(0.01, 500.0)
        ).as((id, name, price) -> new Product("P" + id, name, price, 100));
    }

    @Provide
    Arbitrary<ProductPair> productPairs() {
        return Combinators.combine(
                Arbitraries.doubles().between(0.01, 500.0),
                Arbitraries.doubles().between(0.01, 500.0)
        ).as((firstPrice, secondPrice) -> new ProductPair(
                new Product("P-A", "A", firstPrice, 100),
                new Product("P-B", "B", secondPrice, 100)
        ));
    }
}
