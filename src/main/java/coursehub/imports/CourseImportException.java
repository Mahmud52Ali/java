package coursehub.imports;

import java.util.Objects;

public final class CourseImportException extends Exception {
    private final int recordNumber;

    public CourseImportException(int recordNumber, Throwable cause) {
        super("Ошибка импорта записи " + recordNumber, Objects.requireNonNull(cause, "cause"));
        if (recordNumber <= 0) {
            throw new IllegalArgumentException("Номер записи должен быть положительным");
        }
        this.recordNumber = recordNumber;
    }

    public int recordNumber() {
        return recordNumber;
    }
}
