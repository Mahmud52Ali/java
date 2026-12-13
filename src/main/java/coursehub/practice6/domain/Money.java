package coursehub.practice6.domain;

import coursehub.practice6.numbers.DiscountAllocator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

public final class Money {
    private final BigDecimal amount;
    private final Currency currency;

    private Money(BigDecimal amount, Currency currency) {
        this.amount = amount.setScale(scaleOf(currency), RoundingMode.UNNECESSARY);
        this.currency = currency;
    }

    public static Money of(BigDecimal amount, Currency currency, RoundingMode roundingMode) {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(roundingMode, "roundingMode");
        return new Money(amount.setScale(scaleOf(currency), roundingMode), currency);
    }

    public static Money of(String amount, String currencyCode, RoundingMode roundingMode) {
        return of(new BigDecimal(amount), Currency.getInstance(currencyCode), roundingMode);
    }

    public BigDecimal amount() {
        return amount;
    }

    public Currency currency() {
        return currency;
    }

    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public Money percentage(BigDecimal percent, RoundingMode roundingMode) {
        Objects.requireNonNull(percent, "percent");
        Objects.requireNonNull(roundingMode, "roundingMode");
        if (percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Процент должен быть от 0 до 100");
        }
        BigDecimal value = amount.multiply(percent)
                .divide(BigDecimal.valueOf(100), scaleOf(currency), roundingMode);
        return new Money(value, currency);
    }

    public static List<Money> allocateDiscount(List<Money> lines, Money discount, RoundingMode roundingMode) {
        Objects.requireNonNull(lines, "lines");
        Objects.requireNonNull(discount, "discount");
        for (Money line : lines) {
            line.requireSameCurrency(discount);
        }
        List<BigDecimal> values = lines.stream().map(Money::amount).toList();
        List<BigDecimal> result = DiscountAllocator.allocate(
                values, discount.amount, scaleOf(discount.currency), roundingMode);
        return result.stream().map(value -> new Money(value, discount.currency)).toList();
    }

    private static int scaleOf(Currency currency) {
        int digits = currency.getDefaultFractionDigits();
        if (digits < 0) {
            throw new IllegalArgumentException("Для валюты не определено число десятичных знаков");
        }
        return digits;
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other");
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("Нельзя смешивать разные валюты");
        }
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Money money
                && amount.compareTo(money.amount) == 0
                && currency.equals(money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return amount + " " + currency.getCurrencyCode();
    }

    public static void runDemo() {
        System.out.println("\nЗадание 14. Money");
        Money course = Money.of("100.00", "USD", RoundingMode.HALF_UP);
        System.out.println("Скидка 12.5% от 100 USD: " + course.percentage(new BigDecimal("12.5"), RoundingMode.HALF_UP));
        try {
            course.add(Money.of("100.00", "EUR", RoundingMode.HALF_UP));
        } catch (IllegalArgumentException exception) {
            System.out.println("Смешение валют отклонено: " + exception.getMessage());
        }
    }
}
