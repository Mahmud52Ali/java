package coursehub.demo;

import coursehub.domain.CourseCode;

public final class Task10CourseCode {
    private Task10CourseCode() {
    }

    public static void run() {
        System.out.println("\nЗадание 10. Параметризованный CourseCode");
        System.out.println("java-101 -> " + new CourseCode("java-101").value());
        try {
            new CourseCode("A_1");
        } catch (IllegalArgumentException exception) {
            System.out.println("A_1 -> " + exception.getMessage());
        }
    }
}
