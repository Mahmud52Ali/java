package coursehub.practice6.numbers;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NumberRulesTest {
    @Test
    void nullableIntegerContractRejectsNullAndComparesValues() {
        assertThrows(NullPointerException.class, () -> IntegerPolicy.unbox(null));
        assertThrows(NullPointerException.class, () -> IntegerPolicy.requireValue(null));
        assertEquals(7, IntegerPolicy.requireValue(7));
        assertTrue(IntegerPolicy.sameValue(1000, 1000));
        assertFalse(IntegerPolicy.sameValue(1000, 1001));
    }

    @Test
    void decimalPricesAreAddedWithoutBinaryFloatingPoint() {
        BigDecimal total = DecimalDemo.threeCourseTotal(List.of(
                new BigDecimal("0.10"), new BigDecimal("0.20"), new BigDecimal("0.30")));
        assertEquals(new BigDecimal("0.60"), total);
    }

    @Test
    void decimalDemoRequiresThreePrices() {
        assertThrows(IllegalArgumentException.class,
                () -> DecimalDemo.threeCourseTotal(List.of(new BigDecimal("1.00"))));
    }

    @Test
    void discountRemainderIsAllocatedInInputOrder() {
        List<BigDecimal> result = DiscountAllocator.allocate(
                List.of(new BigDecimal("10.00"), new BigDecimal("10.00"), new BigDecimal("10.00")),
                new BigDecimal("1.00"), 2, RoundingMode.HALF_UP);
        assertEquals(List.of(new BigDecimal("9.66"), new BigDecimal("9.67"), new BigDecimal("9.67")), result);
        assertEquals(new BigDecimal("29.00"), result.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void discountRejectsNegativeAmountAndDiscountAboveSubtotal() {
        assertThrows(IllegalArgumentException.class,
                () -> DiscountAllocator.allocate(List.of(new BigDecimal("5.00")),
                        new BigDecimal("-0.001"), 2, RoundingMode.HALF_UP));
        assertThrows(IllegalArgumentException.class,
                () -> DiscountAllocator.allocate(List.of(new BigDecimal("5.00")),
                        new BigDecimal("5.01"), 2, RoundingMode.HALF_UP));
    }

    @Test
    void explicitRoundingModeControlsDiscountScale() {
        List<BigDecimal> line = List.of(new BigDecimal("10.00"));
        assertEquals(new BigDecimal("8.99"), DiscountAllocator.allocate(
                line, new BigDecimal("1.005"), 2, RoundingMode.HALF_UP).getFirst());
        assertEquals(new BigDecimal("9.00"), DiscountAllocator.allocate(
                line, new BigDecimal("1.005"), 2, RoundingMode.HALF_EVEN).getFirst());
    }

    @Test
    void largeAmountsKeepExactSubtotalAfterAllocation() {
        List<BigDecimal> result = DiscountAllocator.allocate(
                List.of(new BigDecimal("99999999.99"), new BigDecimal("0.01")),
                new BigDecimal("1000.00"), 2, RoundingMode.HALF_UP);
        assertEquals(new BigDecimal("99999000.00"), result.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void seededRandomSourceIsReproducibleAndBounded() {
        int[] first = RandomSampleService.seeded(42).sample(40, -5, 6);
        int[] second = RandomSampleService.seeded(42).sample(40, -5, 6);
        assertArrayEquals(first, second);
        for (int value : first) {
            assertTrue(value >= -5 && value < 6);
        }
    }

    @Test
    void randomSampleRejectsInvalidBounds() {
        assertThrows(IllegalArgumentException.class, () -> RandomSampleService.seeded(1).sample(0, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> RandomSampleService.seeded(1).sample(1, 3, 3));
    }

    @Test
    void sampleStatsComputeLimitsAndRoundedMean() {
        assertEquals(new SampleStats(1, 4, new BigDecimal("2.67")), SampleStats.from(new int[]{1, 3, 4}));
    }
}
