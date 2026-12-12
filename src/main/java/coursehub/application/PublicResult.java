package coursehub.application;

import java.util.Objects;

public record PublicResult<T>(boolean success, T value, PublicErrorCode errorCode) {
    public PublicResult {
        Objects.requireNonNull(errorCode, "errorCode");
        if (success && (value == null || errorCode != PublicErrorCode.NONE)) {
            throw new IllegalArgumentException("Некорректный успешный результат");
        }
        if (!success && (value != null || errorCode == PublicErrorCode.NONE)) {
            throw new IllegalArgumentException("Некорректный ошибочный результат");
        }
    }

    public static <T> PublicResult<T> success(T value) {
        return new PublicResult<>(true, Objects.requireNonNull(value, "value"), PublicErrorCode.NONE);
    }

    public static <T> PublicResult<T> failure(PublicErrorCode errorCode) {
        return new PublicResult<>(false, null, errorCode);
    }
}
