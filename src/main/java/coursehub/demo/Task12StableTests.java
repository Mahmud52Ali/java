package coursehub.demo;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;

public final class Task12StableTests {
    private Task12StableTests() {
    }

    public static void run() {
        System.out.println("\nЗадание 12. Устойчивые тесты");
        Course first = new Course(101, new CourseCode("JAVA-101"), "Java", 32);
        Course second = new Course(102, new CourseCode("SQL-101"), "SQL", 16);
        System.out.println("Каждый тест создаёт свои объекты: " + first.code() + ", " + second.code());
        System.out.println("Тесты не используют текущую папку, общий mutable static state или точный полный toString.");
    }
}
