package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 1 - Specification-Based Testing (Chapter 2)
 *
 * <p>Target class: {@link PriceCalculator}
 *
 * <p>Your goal is to test {@code PriceCalculator.calculate(basePrice, discountRate, taxRate)}
 * using the domain testing technique from Chapter 2:
 * <ol>
 *   <li>Identify equivalence partitions for each input dimension.</li>
 *   <li>Identify boundary values between partitions (on-point / off-point).</li>
 *   <li>Write at least 10 meaningful test cases that cover both partitions and boundaries.</li>
 *   <li>Use {@code @ParameterizedTest} with {@code @CsvSource} for tests that share structure.</li>
 *   <li>Add a comment above each test method explaining which partition or boundary it covers.</li>
 * </ol>
 *
 * <h3>Input dimensions to consider</h3>
 * <ul>
 *   <li><b>basePrice</b> - zero, positive, very large</li>
 *   <li><b>discountRate</b> - 0 (no discount), (0,100) typical, 100 (full discount)</li>
 *   <li><b>taxRate</b> - 0 (no tax), (0,100) typical, 100 (100% tax)</li>
 * </ul>
 */
class PriceCalculatorSpecTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    /** Partition: zero base price - result stays zero for all valid rate partitions. */
    @ParameterizedTest(name = "base=0, discount={0}%, tax={1}%")
    @CsvSource({
        "0.0, 0.0",
        "50.0, 25.0",
        "100.0, 100.0"
    })
    void zeroBasePriceAlwaysReturnsZero(double discountRate, double taxRate) {
        assertThat(calculator.calculate(0.0, discountRate, taxRate)).isEqualTo(0.0);
    }

    /** Boundary: discountRate at lower bound 0% - no discount is applied. */
    @Test
    void discountRateZeroKeepsBasePriceBeforeTax() {
        double result = calculator.calculate(100.0, 0.0, 0.0);

        assertThat(result).isEqualTo(100.0);
    }

    /** Boundary: discountRate just above lower bound - a small discount is applied. */
    @Test
    void discountRateJustAboveZeroAppliesSmallDiscount() {
        double result = calculator.calculate(100.0, 0.01, 0.0);

        assertThat(result).isCloseTo(99.99, within(0.001));
    }

    /** Boundary: discountRate at upper bound 100% - full discount makes price zero. */
    @Test
    void discountRateHundredMakesFinalPriceZero() {
        double result = calculator.calculate(100.0, 100.0, 50.0);

        assertThat(result).isEqualTo(0.0);
    }

    /** Boundary: discountRate just below upper bound - only a tiny amount remains. */
    @Test
    void discountRateJustBelowHundredLeavesTinyPrice() {
        double result = calculator.calculate(100.0, 99.99, 0.0);

        assertThat(result).isCloseTo(0.01, within(0.001));
    }

    /** Boundary: taxRate at lower bound 0% - no tax is added after discount. */
    @Test
    void taxRateZeroAddsNoTax() {
        double result = calculator.calculate(200.0, 25.0, 0.0);

        assertThat(result).isEqualTo(150.0);
    }

    /** Boundary: taxRate just above lower bound - a small tax is added. */
    @Test
    void taxRateJustAboveZeroAddsSmallTax() {
        double result = calculator.calculate(100.0, 0.0, 0.01);

        assertThat(result).isCloseTo(100.01, within(0.001));
    }

    /** Boundary: taxRate at upper bound 100% - discounted price doubles. */
    @Test
    void taxRateHundredDoublesDiscountedPrice() {
        double result = calculator.calculate(100.0, 10.0, 100.0);

        assertThat(result).isEqualTo(180.0);
    }

    /** Boundary: taxRate just below upper bound - tax is almost 100%. */
    @Test
    void taxRateJustBelowHundredAlmostDoublesDiscountedPrice() {
        double result = calculator.calculate(100.0, 0.0, 99.99);

        assertThat(result).isCloseTo(199.99, within(0.001));
    }

    /** Partition: typical positive values - formula applies discount first and tax second. */
    @ParameterizedTest(name = "base={0}, discount={1}%, tax={2}% => {3}")
    @CsvSource({
        "100.0, 10.0, 20.0, 108.0",
        "250.0, 20.0, 15.0, 230.0",
        "80.0, 12.5, 8.0, 75.6"
    })
    void typicalPositiveValuesUseDiscountThenTax(
            double basePrice,
            double discountRate,
            double taxRate,
            double expected) {
        double result = calculator.calculate(basePrice, discountRate, taxRate);

        assertThat(result).isCloseTo(expected, within(0.001));
    }

    /** Partition: very large base price - calculation remains proportional and non-negative. */
    @Test
    void veryLargeBasePriceIsCalculatedCorrectly() {
        double result = calculator.calculate(1_000_000.0, 5.0, 18.0);

        assertThat(result).isEqualTo(1_121_000.0);
    }

    /** Invalid partition: inputs outside the valid domain should be rejected by contracts. */
    @ParameterizedTest(name = "base={0}, discount={1}, tax={2}")
    @CsvSource({
        "-0.01, 0.0, 0.0",
        "100.0, -0.01, 0.0",
        "100.0, 100.01, 0.0",
        "100.0, 0.0, -0.01",
        "100.0, 0.0, 100.01"
    })
    void invalidInputsViolateCalculatorContract(double basePrice, double discountRate, double taxRate) {
        assertThatThrownBy(() -> calculator.calculate(basePrice, discountRate, taxRate))
                .isInstanceOf(AssertionError.class);
    }
}
