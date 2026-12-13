package coursehub.practice6.numbers;

import java.math.BigDecimal;
import java.util.List;

public final class DecimalDemo {
    private DecimalDemo() {
    }

    public static BigDecimal threeCourseTotal(List<BigDecimal> prices) {
        if (prices.size() != 3) {
            throw new IllegalArgumentException("Нужно передать цены трёх курсов");
        }
        return prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static void run() {
        System.out.println("\nЗадание 5. BigDecimal и double");
        System.out.println("new BigDecimal(0.1): " + new BigDecimal(0.1));
        System.out.println("BigDecimal.valueOf(0.1): " + BigDecimal.valueOf(0.1));
        System.out.println("new BigDecimal(\"0.1\"): " + new BigDecimal("0.1"));
        System.out.println("Три курса: " + threeCourseTotal(List.of(
                new BigDecimal("99.90"), new BigDecimal("120.00"), new BigDecimal("50.55"))));
    }
}
