package coursehub.demo;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;
import coursehub.domain.CourseStatus;
import coursehub.domain.EnrollmentRejectedException;
import coursehub.domain.EnrollmentService;
import coursehub.domain.StorageException;

public final class Task13DecisionTable {
    private Task13DecisionTable() {
    }

    public static void run() {
        System.out.println("\nЗадание 13. Таблица решений зачисления");
        show("открыт, место есть, prerequisite выполнен", course(CourseStatus.OPEN, 1, null), true, false);
        show("закрыт", course(CourseStatus.CLOSED, 1, null), true, false);
        show("мест нет", course(CourseStatus.OPEN, 0, null), true, false);
        show("prerequisite не выполнен", course(CourseStatus.OPEN, 1, new CourseCode("JAVA-101")), false, false);
        show("повторная заявка", course(CourseStatus.OPEN, 1, null), true, true);
    }

    private static Course course(CourseStatus status, int capacity, CourseCode prerequisite) {
        return new Course(101, new CourseCode("SQL-101"), "SQL", 16, status, capacity, prerequisite);
    }

    private static void show(String scenario, Course course, boolean prerequisiteCompleted, boolean duplicate) {
        try {
            if (duplicate) {
                new EnrollmentService().enroll(17, course, prerequisiteCompleted);
            }
            new EnrollmentService().enroll(17, course, prerequisiteCompleted);
            System.out.println(scenario + " -> зачислен");
        } catch (EnrollmentRejectedException exception) {
            System.out.println(scenario + " -> " + exception.reasonCode());
        } catch (StorageException exception) {
            throw new IllegalStateException("Неожиданный тип ошибки", exception);
        }
    }
}
