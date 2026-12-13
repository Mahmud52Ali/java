package coursehub.practice6.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.Objects;

public final class PricingService {
    private static final RoundingMode DEMO_ROUNDING = RoundingMode.HALF_UP;
    private final EarlyBirdPolicy earlyBirdPolicy;
    private final RoundingMode roundingMode;

    public PricingService(EarlyBirdPolicy earlyBirdPolicy, RoundingMode roundingMode) {
        this.earlyBirdPolicy = Objects.requireNonNull(earlyBirdPolicy, "earlyBirdPolicy");
        this.roundingMode = Objects.requireNonNull(roundingMode, "roundingMode");
    }

    public Money priceAt(CourseOffering offering, Instant purchaseAt) {
        Money fullPrice = offering.price();
        if (!earlyBirdPolicy.appliesAt(purchaseAt)) {
            return fullPrice;
        }
        Money discount = fullPrice.percentage(earlyBirdPolicy.discountPercent(), roundingMode);
        return fullPrice.subtract(discount);
    }

    public static void runDemo() {
        System.out.println("\nЗадание 15. Расписание, ранняя цена и возврат");
        WebinarSeriesPlan plan = new WebinarSeriesPlan(
                LocalDate.of(2028, 2, 29), 3, Period.ofWeeks(1),
                LocalTime.of(2, 30), ZoneId.of("America/New_York"));
        CourseOffering offering = new CourseOffering(
                new coursehub.practice6.strings.CourseCode("JAVA", "101"),
                CourseTitle.from("Java: вебинары"), Instant.parse("2028-03-05T16:00:00Z"),
                ZoneId.of("America/New_York"), Money.of("100.00", "USD", DEMO_ROUNDING), plan);
        PricingService service = new PricingService(
                new EarlyBirdPolicy(Instant.parse("2028-03-01T00:00:00Z"), BigDecimal.TEN), DEMO_ROUNDING);
        System.out.println("Занятия: " + plan.sessions());
        System.out.println("Ранняя цена: " + service.priceAt(offering, Instant.parse("2028-02-29T23:59:59Z")));
        System.out.println("Цена ровно на границе: " + service.priceAt(offering, Instant.parse("2028-03-01T00:00:00Z")));
        Purchase purchase = new Purchase(Money.of("100.00", "USD", DEMO_ROUNDING),
                Instant.parse("2028-03-01T00:00:00Z"), plan.sessionCount(), 1);
        System.out.println("Возврат за оставшиеся занятия: " + new RefundService(DEMO_ROUNDING).refund(purchase));
    }
}
