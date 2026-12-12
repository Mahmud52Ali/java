package coursehub.demo;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;
import coursehub.domain.CourseStatus;
import coursehub.domain.EnrollmentRejectedException;
import coursehub.domain.EnrollmentService;
import coursehub.domain.ReasonCode;
import coursehub.domain.StorageException;

public final class Task11RejectedEnrollment {
    private Task11RejectedEnrollment() {
    }

    public static void run() {
        System.out.println("\nЗадание 11. Исключение и состояние после отказа");
        Course fullCourse = new Course(
                101,
                new CourseCode("JAVA-101"),
                "Java",
                32,
                CourseStatus.OPEN,
                0,
                null
        );
        try {
            new EnrollmentService().enroll(17, fullCourse, true);
        } catch (EnrollmentRejectedException exception) {
            System.out.println("reasonCode=" + exception.reasonCode() + ", studentId=" + exception.studentId());
            System.out.println("Поле студентов после отказа: " + fullCourse.studentIds());
            System.out.println("Ожидаемый код: " + ReasonCode.COURSE_FULL);
        } catch (StorageException exception) {
            throw new IllegalStateException("Неожиданный тип ошибки", exception);
        }
    }
}
