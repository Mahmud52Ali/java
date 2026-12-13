package coursehub.practice6.numbers;

import java.util.Objects;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

public final class RandomSampleService {
    private final RandomGenerator random;

    public RandomSampleService(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public static RandomSampleService production() {
        return new RandomSampleService(RandomGenerator.getDefault());
    }

    public static RandomSampleService seeded(long seed) {
        return new RandomSampleService(RandomGeneratorFactory.of("L64X128MixRandom").create(seed));
    }

    public int[] sample(int size, int minimumInclusive, int maximumExclusive) {
        if (size < 1 || minimumInclusive >= maximumExclusive) {
            throw new IllegalArgumentException("Размер и границы выборки заданы неверно");
        }
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = random.nextInt(minimumInclusive, maximumExclusive);
        }
        return values;
    }

    public static void runDemo() {
        System.out.println("\nЗадание 7. RandomGenerator с seed");
        int[] sample = seeded(2026L).sample(10, 1, 101);
        System.out.println("Выборка: " + java.util.Arrays.toString(sample));
        System.out.println("Статистика: " + SampleStats.from(sample));
        System.out.println("В приложении используйте production(); фиксированный seed нужен тестам.");
    }
}
