package coursehub.domain;

import java.util.Objects;

public final class DomainValidationException extends RuntimeException {
    private final ValidationCode validationCode;

    public DomainValidationException(ValidationCode validationCode, String message) {
        super(message);
        this.validationCode = Objects.requireNonNull(validationCode, "validationCode");
    }

    public ValidationCode validationCode() {
        return validationCode;
    }
}
