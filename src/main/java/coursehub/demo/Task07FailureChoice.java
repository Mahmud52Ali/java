package coursehub.demo;

import coursehub.application.CourseQueries;
import coursehub.domain.Course;
import coursehub.domain.CourseCode;
import coursehub.imports.CourseImporter;

import java.math.BigDecimal;
import java.util.Map;

public final class Task07FailureChoice {
    private Task07FailureChoice() {
    }

    public static void run() {
        System.out.println("\nЗадание 7. Ошибка как значение или исключение");
        Course course = new Course(101, new CourseCode("JAVA-101"), "Java", 32);
        CourseQueries queries = new CourseQueries(new CourseImporter());
        System.out.println("findCourse: " + queries.findCourse(Map.of(101L, course), 999).isEmpty());
        System.out.println("parseCourse success: " + queries.parseCourse("SQL-101,SQL,16", 1).isSuccess());
        System.out.println("parseCourse failure: " + queries.parseCourse("SQL-101,SQL,wrong", 2).error());
        System.out.println("calculatePrice: " + queries.calculatePrice(3, new BigDecimal("250")));
        System.out.println("enroll сообщает ожидаемый отказ checked EnrollmentRejectedException; случай показан в задании 11.");
    }
}
