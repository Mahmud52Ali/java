package coursehub.practice6.domain;

import java.time.Instant;
import java.util.Objects;

public record Purchase(Money paid, Instant purchasedAt, int totalSessions, int completedSessions) {
    public Purchase {
        Objects.requireNonNull(paid, "paid");
        Objects.requireNonNull(purchasedAt, "purchasedAt");
        if (totalSessions < 1 || completedSessions < 0 || completedSessions > totalSessions) {
            throw new IllegalArgumentException("Некорректное число занятий");
        }
    }
}
