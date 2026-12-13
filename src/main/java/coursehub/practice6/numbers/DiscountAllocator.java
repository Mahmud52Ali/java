package coursehub.practice6.numbers;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DiscountAllocator {
    private DiscountAllocator() {
    }

    public static List<BigDecimal> allocate(
            List<BigDecimal> lineAmounts, BigDecimal discount, int scale, RoundingMode roundingMode) {
        Objects.requireNonNull(lineAmounts, "lineAmounts");
        Objects.requireNonNull(discount, "discount");
        Objects.requireNonNull(roundingMode, "roundingMode");
        if (lineAmounts.isEmpty() || scale < 0) {
            throw new IllegalArgumentException("Нужны позиции и неотрицательный scale");
        }

        List<BigDecimal> normalized = lineAmounts.stream()
                .map(amount -> Objects.requireNonNull(amount, "Сумма позиции")
                        .setScale(scale, roundingMode))
                .toList();
        if (normalized.stream().anyMatch(amount -> amount.signum() < 0)) {
            throw new IllegalArgumentException("Суммы позиций не могут быть отрицательными");
        }
        if (discount.signum() < 0) {
            throw new IllegalArgumentException("Скидка не может быть отрицательной");
        }

        BigDecimal total = normalized.stream().reduce(BigDecimal.ZERO.setScale(scale), BigDecimal::add);
        BigDecimal roundedDiscount = discount.setScale(scale, roundingMode);
        if (roundedDiscount.signum() < 0 || roundedDiscount.compareTo(total) > 0) {
            throw new IllegalArgumentException("Скидка должна быть от нуля до общей суммы");
        }
        if (total.signum() == 0) {
            return List.copyOf(normalized);
        }

        BigInteger totalUnits = total.movePointRight(scale).toBigIntegerExact();
        BigInteger discountUnits = roundedDiscount.movePointRight(scale).toBigIntegerExact();
        List<BigInteger> shares = new ArrayList<>(normalized.size());
        BigInteger allocatedUnits = BigInteger.ZERO;
        for (BigDecimal amount : normalized) {
            BigInteger lineUnits = amount.movePointRight(scale).toBigIntegerExact();
            BigInteger shareUnits = discountUnits.multiply(lineUnits).divideAndRemainder(totalUnits)[0];
            shares.add(shareUnits);
            allocatedUnits = allocatedUnits.add(shareUnits);
        }

        int remainingUnits = discountUnits.subtract(allocatedUnits).intValueExact();
        for (int i = 0; i < shares.size() && remainingUnits > 0; i++) {
            if (normalized.get(i).signum() > 0) {
                shares.set(i, shares.get(i).add(BigInteger.ONE));
                remainingUnits--;
            }
        }
        if (remainingUnits != 0) {
            throw new IllegalStateException("Не удалось распределить остаток округления");
        }

        List<BigDecimal> result = new ArrayList<>(normalized.size());
        for (int i = 0; i < normalized.size(); i++) {
            BigInteger lineUnits = normalized.get(i).movePointRight(scale).toBigIntegerExact();
            BigInteger remainingLineUnits = lineUnits.subtract(shares.get(i));
            result.add(new BigDecimal(remainingLineUnits, scale));
        }
        return List.copyOf(result);
    }

    public static void runDemo() {
        System.out.println("\nЗадание 6. Распределение скидки");
        List<BigDecimal> result = allocate(
                List.of(new BigDecimal("10.00"), new BigDecimal("10.00"), new BigDecimal("10.00")),
                new BigDecimal("1.00"), 2, RoundingMode.HALF_UP);
        System.out.println("После скидки 1.00 на три равные позиции: " + result);
        System.out.println("Итог: " + result.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
