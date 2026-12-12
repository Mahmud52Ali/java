package coursehub.domain;

import java.util.Locale;
import java.util.Objects;

public record CourseCode(String value) {
    public CourseCode {
        Objects.requireNonNull(value, "value");
        value = value.trim().toUpperCase(Locale.ROOT);
        if (!value.matches("[A-Z]{2,6}-[0-9]{2,4}")) {
            throw new IllegalArgumentException("Некорректный код курса");
        }
    }
}
