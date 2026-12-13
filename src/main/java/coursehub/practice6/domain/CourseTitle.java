package coursehub.practice6.domain;

import java.util.Locale;
import java.util.Objects;

public record CourseTitle(String displayValue, String searchKey) {
    public CourseTitle {
        Objects.requireNonNull(displayValue, "displayValue");
        Objects.requireNonNull(searchKey, "searchKey");
        if (displayValue.isEmpty()) {
            throw new IllegalArgumentException("Название курса не может быть пустым");
        }
        if (!displayValue.equals(collapse(displayValue))) {
            throw new IllegalArgumentException("displayValue должен быть очищенным отображаемым названием");
        }
        if (!searchKey.equals(key(displayValue))) {
            throw new IllegalArgumentException("searchKey должен соответствовать displayValue");
        }
    }

    public static CourseTitle from(String source) {
        String display = collapse(Objects.requireNonNull(source, "source"));
        if (display.isEmpty()) {
            throw new IllegalArgumentException("Название курса не может быть пустым");
        }
        return new CourseTitle(display, key(display));
    }

    private static String collapse(String value) {
        return value.replaceAll("[\\p{Z}\\s]+", " ").strip();
    }

    private static String key(String value) {
        return collapse(value).toLowerCase(Locale.ROOT);
    }

    public static void runDemo() {
        System.out.println("\nЗадание 13. Нормализованный поиск");
        CourseTitle first = from("  Java   для   начинающих ");
        CourseTitle second = from("JAVA для начинающих");
        System.out.println("Отображение: «" + first.displayValue() + "»; ключ: «" + first.searchKey() + "»");
        System.out.println("Разные исходники имеют один ключ: " + first.searchKey().equals(second.searchKey()));
    }
}
