package coursehub.demo;

import coursehub.application.CourseHubBoundary;
import coursehub.application.PublicResult;
import coursehub.domain.Course;
import coursehub.domain.CourseCode;
import coursehub.domain.EnrollmentService;
import coursehub.domain.StorageException;
import coursehub.imports.CourseImporter;

import java.io.IOException;
import java.io.StringReader;

public final class Task15ErrorBoundary {
    private Task15ErrorBoundary() {
    }

    public static void run() throws IOException {
        System.out.println("\nЗадание 15. Полная граница ошибок");
        Course course = new Course(101, new CourseCode("JAVA-101"), "Java", 32);
        CourseHubBoundary boundary = new CourseHubBoundary(
                new EnrollmentService(),
                new CourseImporter(),
                error -> System.out.println("Внутренний журнал: " + error.getClass().getSimpleName())
        );
        PublicResult<Course> result = boundary.enroll(17, course, true);
        System.out.println("Публичный ответ: " + result.errorCode() + ", success=" + result.success());

        PublicResult<?> importResult = boundary.importCourses(new StringReader("JAVA-101,Java,32\n"));
        System.out.println("Импорт: " + importResult.errorCode() + ", success=" + importResult.success());

        IOException cause = new IOException("database unavailable");
        CourseHubBoundary failingBoundary = new CourseHubBoundary(
                new EnrollmentService((studentId, courseId) -> {
                    throw new StorageException("Не удалось записать зачисление", cause);
                }),
                new CourseImporter(),
                error -> System.out.println("Причина инфраструктурного отказа сохранена в журнале: "
                        + (error.getCause() == cause))
        );
        System.out.println("Сбой хранилища: " + failingBoundary.enroll(18, course, true).errorCode());
    }
}
