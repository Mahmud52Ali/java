package coursehub.practice6.numbers;

import java.util.Objects;

public final class IntegerPolicy {
    private IntegerPolicy() {
    }

    public static int requireValue(Integer value) {
        return Objects.requireNonNull(value, "Число обязательно");
    }

    public static int unbox(Integer value) {
        return value;
    }

    public static boolean sameValue(Integer first, Integer second) {
        return Objects.equals(first, second);
    }

    public static void run() {
        System.out.println("\nЗадание 4. Autoboxing и null");
        Integer smallA = 127;
        Integer smallB = 127;
        Integer largeA = 1000;
        Integer largeB = 1000;
        System.out.println("== для 127: " + (smallA == smallB) + "; == для 1000: " + (largeA == largeB));
        System.out.println("Сравнение значений: " + sameValue(largeA, largeB));
        try {
            unbox(null);
        } catch (NullPointerException exception) {
            System.out.println("Unboxing null воспроизводит NullPointerException");
        }
        try {
            requireValue(null);
        } catch (NullPointerException exception) {
            System.out.println("null отвергнут явным контрактом: " + exception.getMessage());
        }
    }
}
