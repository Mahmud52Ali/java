package coursehub.demo;

import coursehub.domain.EnrollmentRejectedException;
import coursehub.domain.ReasonCode;

import java.io.IOException;

public final class Task03EnrollmentException {
    private Task03EnrollmentException() {
    }

    public static void run() {
        System.out.println("\nЗадание 3. Собственное исключение");
        IOException cause = new IOException("storage detail");
        EnrollmentRejectedException exception = new EnrollmentRejectedException(
                17,
                101,
                ReasonCode.COURSE_FULL,
                cause
        );
        System.out.println("studentId=" + exception.studentId());
        System.out.println("courseId=" + exception.courseId());
        System.out.println("reasonCode=" + exception.reasonCode());
        System.out.println("message=" + exception.getMessage());
        System.out.println("cause preserved=" + (exception.getCause() == cause));
        System.out.println("toString=" + exception);
    }
}
