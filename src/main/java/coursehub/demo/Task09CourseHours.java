package coursehub.demo;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;
import coursehub.domain.DomainValidationException;

public final class Task09CourseHours {
    private Task09CourseHours() {
    }

    public static void run() {
        System.out.println("\nЗадание 9. Границы длительности курса");
        showHours(0);
        showHours(Course.MIN_DURATION_HOURS);
        showHours(Course.MAX_DURATION_HOURS);
        showHours(Course.MAX_DURATION_HOURS + 1);
    }

    private static void showHours(int hours) {
        try {
            new Course(1, new CourseCode("JAVA-101"), "Java", hours);
            System.out.println(hours + " часов: допустимо");
        } catch (DomainValidationException exception) {
            System.out.println(hours + " часов: отказано");
        }
    }
}
