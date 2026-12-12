package coursehub.domain;

import java.util.Objects;

public final class StorageException extends Exception {
    public StorageException(String message, Throwable cause) {
        super(message, Objects.requireNonNull(cause, "cause"));
    }
}
