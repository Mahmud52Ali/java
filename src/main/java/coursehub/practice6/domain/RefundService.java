package coursehub.practice6.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class RefundService {
    private final RoundingMode roundingMode;

    public RefundService(RoundingMode roundingMode) {
        this.roundingMode = Objects.requireNonNull(roundingMode, "roundingMode");
    }

    public Money refund(Purchase purchase) {
        Objects.requireNonNull(purchase, "purchase");
        int remaining = purchase.totalSessions() - purchase.completedSessions();
        BigDecimal amount = purchase.paid().amount()
                .multiply(BigDecimal.valueOf(remaining))
                .divide(BigDecimal.valueOf(purchase.totalSessions()),
                        purchase.paid().amount().scale(), roundingMode);
        return Money.of(amount, purchase.paid().currency(), RoundingMode.UNNECESSARY);
    }
}
