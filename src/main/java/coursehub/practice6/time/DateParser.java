package coursehub.practice6.time;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class DateParser {
    private static final DateTimeFormatter FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern("dd.MM.uuuu")
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private DateParser() {
    }

    public static LocalDate parse(String field, String input) {
        try {
            return LocalDate.parse(input, FORMATTER);
        } catch (DateTimeParseException exception) {
            throw new InvalidDateFieldException(field, input, exception);
        }
    }

    public static void runDemo() {
        System.out.println("\nЗадание 10. Строгий DateTimeFormatter");
        for (String value : new String[]{"29.02.2028", "29.02.2027", "01.03.2028 extra"}) {
            try {
                System.out.println(value + " -> " + parse("дата начала", value));
            } catch (InvalidDateFieldException exception) {
                System.out.println(exception.getMessage() + "; причина: " + exception.getCause().getClass().getSimpleName());
            }
        }
    }
}
