package coursehub.result;

import java.util.Objects;

public final class Result<T> {
    private final T value;
    private final String error;

    private Result(T value, String error) {
        if ((value == null) == (error == null)) {
            throw new IllegalArgumentException("Нужен ровно один результат: значение или ошибка");
        }
        this.value = value;
        this.error = error;
    }

    public static <T> Result<T> success(T value) {
        return new Result<>(Objects.requireNonNull(value, "value"), null);
    }

    public static <T> Result<T> failure(String error) {
        String message = Objects.requireNonNull(error, "error").trim();
        if (message.isEmpty()) {
            throw new IllegalArgumentException("Причина ошибки не задана");
        }
        return new Result<>(null, message);
    }

    public boolean isSuccess() {
        return error == null;
    }

    public T value() {
        if (!isSuccess()) {
            throw new IllegalStateException("У результата нет значения");
        }
        return value;
    }

    public String error() {
        if (isSuccess()) {
            throw new IllegalStateException("У успешного результата нет ошибки");
        }
        return error;
    }
}
