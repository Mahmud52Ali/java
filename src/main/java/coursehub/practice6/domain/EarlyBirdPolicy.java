package coursehub.practice6.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record EarlyBirdPolicy(Instant cutoff, BigDecimal discountPercent) {
    public EarlyBirdPolicy {
        Objects.requireNonNull(cutoff, "cutoff");
        Objects.requireNonNull(discountPercent, "discountPercent");
        if (discountPercent.signum() < 0 || discountPercent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Скидка должна быть от 0 до 100 процентов");
        }
    }

    public boolean appliesAt(Instant purchaseAt) {
        return Objects.requireNonNull(purchaseAt, "purchaseAt").isBefore(cutoff);
    }
}
