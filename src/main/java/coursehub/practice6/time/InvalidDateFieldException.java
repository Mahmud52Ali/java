package coursehub.practice6.time;

import java.time.format.DateTimeParseException;

public final class InvalidDateFieldException extends IllegalArgumentException {
    private final String field;
    private final String input;

    public InvalidDateFieldException(String field, String input, DateTimeParseException cause) {
        super("Поле «" + field + "» содержит неверную дату: «" + input + "»", cause);
        this.field = field;
        this.input = input;
    }

    public String field() {
        return field;
    }

    public String input() {
        return input;
    }
}
