package coursehub.demo;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;

public final class Task08Aaa {
    private Task08Aaa() {
    }

    public static void run() {
        System.out.println("\nЗадание 8. Первый тест по AAA");
        Course course = new Course(101, new CourseCode("JAVA-101"), "Java", 32);
        int completedHours = course.completeHours(4);
        System.out.println("Arrange: создан курс Java; Act: completeHours(4); Assert: completedHours=" + completedHours);
        System.out.println("JUnit Jupiter подключён в Gradle; тест расположен в src/test/java.");
    }
}
