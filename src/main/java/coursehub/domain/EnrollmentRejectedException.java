package coursehub.domain;

import java.util.Objects;

public final class EnrollmentRejectedException extends Exception {
    private final long studentId;
    private final long courseId;
    private final ReasonCode reasonCode;

    public EnrollmentRejectedException(long studentId, long courseId, ReasonCode reasonCode) {
        this(studentId, courseId, reasonCode, null);
    }

    public EnrollmentRejectedException(
            long studentId,
            long courseId,
            ReasonCode reasonCode,
            Throwable cause
    ) {
        super("Зачисление отклонено: " + Objects.requireNonNull(reasonCode, "reasonCode"), cause);
        this.studentId = studentId;
        this.courseId = courseId;
        this.reasonCode = reasonCode;
    }

    public long studentId() {
        return studentId;
    }

    public long courseId() {
        return courseId;
    }

    public ReasonCode reasonCode() {
        return reasonCode;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + ": " + getMessage();
    }
}
