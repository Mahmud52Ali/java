package coursehub.practice6.numbers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

public record SampleStats(int minimum, int maximum, BigDecimal average) {
    public static SampleStats from(int[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("Выборка не может быть пустой");
        }
        int minimum = Arrays.stream(values).min().orElseThrow();
        int maximum = Arrays.stream(values).max().orElseThrow();
        BigDecimal average = BigDecimal.valueOf(Arrays.stream(values).asLongStream().sum())
                .divide(BigDecimal.valueOf(values.length), 2, RoundingMode.HALF_UP);
        return new SampleStats(minimum, maximum, average);
    }
}
