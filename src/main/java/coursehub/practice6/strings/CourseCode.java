package coursehub.practice6.strings;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record CourseCode(String prefix, String number) {
    private static final Pattern CODE_PATTERN = Pattern.compile("([A-Z]{2,6})-([0-9]{2,4})");

    public CourseCode {
        Objects.requireNonNull(prefix, "prefix");
        Objects.requireNonNull(number, "number");
        if (!prefix.matches("[A-Z]{2,6}") || !number.matches("[0-9]{2,4}")) {
            throw new IllegalArgumentException("Неверные группы кода курса");
        }
    }

    public static CourseCode parse(String text) {
        Objects.requireNonNull(text, "text");
        Matcher matcher = CODE_PATTERN.matcher(text);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Код должен полностью соответствовать виду JAVA-101");
        }
        return new CourseCode(matcher.group(1), matcher.group(2));
    }

    public String value() {
        return prefix + "-" + number;
    }

    public static void runDemo() {
        System.out.println("\nЗадание 3. Regex с группами");
        for (String value : new String[]{"JAVA-101", "PY-2026", "java-101", "JAVA-101x", "JAVA -101", "JAVÉ-101", "ＪＡＶＡ-101"}) {
            try {
                CourseCode code = parse(value);
                System.out.println(value + " -> prefix=" + code.prefix() + ", number=" + code.number());
            } catch (IllegalArgumentException exception) {
                System.out.println(value + " -> отказ");
            }
        }
    }
}
