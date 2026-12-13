package coursehub.practice6.domain;

import coursehub.practice6.strings.CourseCode;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainPricingTest {
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    @Test
    void courseTitleKeepsDisplayAndSearchFormsSeparate() {
        CourseTitle first = CourseTitle.from("  Java\u00a0  для   курса ");
        CourseTitle second = CourseTitle.from("JAVA для курса");
        assertEquals("Java для курса", first.displayValue());
        assertEquals("java для курса", first.searchKey());
        assertEquals(first.searchKey(), second.searchKey());
        assertNotEquals(first.displayValue(), second.displayValue());
    }

    @Test
    void courseTitleRejectsBlankInput() {
        assertThrows(IllegalArgumentException.class, () -> CourseTitle.from("  \t "));
        assertThrows(IllegalArgumentException.class, () -> new CourseTitle("", ""));
    }

    @Test
    void moneyRoundsAtCreationAndHasScaleIndependentValueEquality() {
        Money first = Money.of("1.005", "USD", RoundingMode.HALF_UP);
        Money second = Money.of(new BigDecimal("1.01"), java.util.Currency.getInstance("USD"), ROUNDING);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void moneyAddsSubtractsAndCalculatesPercentages() {
        Money price = Money.of("100.00", "USD", ROUNDING);
        assertEquals(Money.of("115.00", "USD", ROUNDING), price.add(Money.of("15.00", "USD", ROUNDING)));
        assertEquals(Money.of("85.00", "USD", ROUNDING), price.subtract(Money.of("15.00", "USD", ROUNDING)));
        assertEquals(Money.of("12.50", "USD", ROUNDING), price.percentage(new BigDecimal("12.5"), ROUNDING));
    }

    @Test
    void moneyDoesNotMixCurrencies() {
        Money usd = Money.of("10.00", "USD", ROUNDING);
        Money eur = Money.of("10.00", "EUR", ROUNDING);
        assertThrows(IllegalArgumentException.class, () -> usd.add(eur));
        assertThrows(IllegalArgumentException.class, () -> usd.subtract(eur));
        assertThrows(IllegalArgumentException.class,
                () -> Money.allocateDiscount(List.of(usd), eur, ROUNDING));
    }

    @Test
    void moneyAllocationRetainsTotalAndAllocatesCentsDeterministically() {
        Money discount = Money.of("1.00", "USD", ROUNDING);
        List<Money> result = Money.allocateDiscount(List.of(
                Money.of("10.00", "USD", ROUNDING), Money.of("10.00", "USD", ROUNDING),
                Money.of("10.00", "USD", ROUNDING)), discount, ROUNDING);
        assertEquals(List.of(Money.of("9.66", "USD", ROUNDING), Money.of("9.67", "USD", ROUNDING),
                Money.of("9.67", "USD", ROUNDING)), result);
    }

    @Test
    void earlyBirdCutoffIncludesInstantsBeforeButNotAtCutoff() {
        Instant cutoff = Instant.parse("2028-03-01T00:00:00Z");
        EarlyBirdPolicy policy = new EarlyBirdPolicy(cutoff, BigDecimal.TEN);
        assertTrue(policy.appliesAt(cutoff.minusNanos(1)));
        assertFalse(policy.appliesAt(cutoff));
        assertFalse(policy.appliesAt(cutoff.plusNanos(1)));
    }

    @Test
    void priceChangesAtTheExactCutoff() {
        CourseOffering offering = offering(Money.of("100.00", "USD", ROUNDING), standardPlan());
        PricingService service = new PricingService(
                new EarlyBirdPolicy(Instant.parse("2028-03-01T00:00:00Z"), BigDecimal.TEN), ROUNDING);
        assertEquals(Money.of("90.00", "USD", ROUNDING),
                service.priceAt(offering, Instant.parse("2028-02-29T23:59:59Z")));
        assertEquals(Money.of("100.00", "USD", ROUNDING),
                service.priceAt(offering, Instant.parse("2028-03-01T00:00:00Z")));
        assertEquals(Money.of("100.00", "USD", ROUNDING),
                service.priceAt(offering, Instant.parse("2028-03-01T00:00:00.000000001Z")));
    }

    @Test
    void webinarPlanUsesLeapDayAndExplicitGapPolicy() {
        WebinarSeriesPlan plan = new WebinarSeriesPlan(LocalDate.of(2028, 2, 29), 1,
                Period.ofWeeks(1), LocalTime.of(10, 0), ZoneId.of("America/New_York"));
        assertEquals(LocalDate.of(2028, 2, 29), plan.sessions().getFirst().toLocalDate());
        WebinarSeriesPlan gapPlan = new WebinarSeriesPlan(LocalDate.of(2026, 3, 8), 1,
                Period.ofDays(1), LocalTime.of(2, 30), ZoneId.of("America/New_York"));
        assertEquals(LocalTime.of(3, 30), gapPlan.sessions().getFirst().toLocalTime());
        assertEquals(LocalDate.of(2026, 3, 8), gapPlan.sessions().getFirst().toLocalDate());
    }

    @Test
    void courseOfferingRequiresPlanInOrganizerZone() {
        WebinarSeriesPlan plan = standardPlan();
        assertThrows(IllegalArgumentException.class, () -> new CourseOffering(
                CourseCode.parse("JAVA-101"), CourseTitle.from("Java webinars"),
                Instant.parse("2028-03-05T16:00:00Z"), ZoneId.of("Europe/Berlin"),
                Money.of("100.00", "USD", ROUNDING), plan));
    }

    @Test
    void refundIsProportionalToRemainingSessionsAndRoundedExplicitly() {
        Purchase purchase = new Purchase(Money.of("100.00", "USD", ROUNDING),
                Instant.parse("2028-03-01T00:00:00Z"), 3, 1);
        assertEquals(Money.of("66.67", "USD", ROUNDING), new RefundService(ROUNDING).refund(purchase));
    }

    @Test
    void refundReturnsZeroWhenAllSessionsAreComplete() {
        Purchase purchase = new Purchase(Money.of("100.00", "USD", ROUNDING),
                Instant.parse("2028-03-01T00:00:00Z"), 3, 3);
        assertEquals(Money.of("0.00", "USD", ROUNDING), new RefundService(ROUNDING).refund(purchase));
    }

    private static WebinarSeriesPlan standardPlan() {
        return new WebinarSeriesPlan(LocalDate.of(2028, 2, 29), 3, Period.ofWeeks(1),
                LocalTime.of(10, 0), ZoneId.of("America/New_York"));
    }

    private static CourseOffering offering(Money price, WebinarSeriesPlan plan) {
        return new CourseOffering(CourseCode.parse("JAVA-101"), CourseTitle.from("Java webinars"),
                Instant.parse("2028-03-05T16:00:00Z"), ZoneId.of("America/New_York"), price, plan);
    }
}
