package coursehub.demo;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public final class Task01StackTrace {
    private Task01StackTrace() {
    }

    public static void run() {
        System.out.println("\nЗадание 1. Чтение stack trace");
        Map<Long, Course> courses = new HashMap<>();
        try {
            importEnrollment(courses, 404);
        } catch (NoSuchElementException exception) {
            System.out.println("Тип: " + exception.getClass().getSimpleName());
            System.out.println("Сообщение: " + exception.getMessage());
            System.out.println("Место возникновения: " + exception.getStackTrace()[0]);
            System.out.println("Путь вызовов:");
            for (int index = 0; index < Math.min(4, exception.getStackTrace().length); index++) {
                System.out.println("  " + exception.getStackTrace()[index].getMethodName());
            }
        }
        courses.put(404L, new Course(404, new CourseCode("JAVA-101"), "Java", 32));
        System.out.println("После исправления источника данных: " + importEnrollment(courses, 404).title());
    }

    private static Course importEnrollment(Map<Long, Course> courses, long courseId) {
        return validateAndEnroll(courses, courseId);
    }

    private static Course validateAndEnroll(Map<Long, Course> courses, long courseId) {
        return requireCourse(courses, courseId);
    }

    private static Course requireCourse(Map<Long, Course> courses, long courseId) {
        Course course = courses.get(courseId);
        if (course == null) {
            throw new NoSuchElementException("Курс с ID " + courseId + " отсутствует в каталоге");
        }
        return course;
    }
}
