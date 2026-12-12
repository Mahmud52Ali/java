package coursehub.demo;

import coursehub.imports.CourseImportException;
import coursehub.imports.CourseImporter;

public final class Task06ImportBoundary {
    private Task06ImportBoundary() {
    }

    public static void run() {
        System.out.println("\nЗадание 6. Граница перевода исключения");
        try {
            new CourseImporter().parseRecord("JAVA-101,Java,не число", 8);
        } catch (CourseImportException exception) {
            System.out.println("Ошибка в записи " + exception.recordNumber());
            System.out.println("Причина сохранена: " + exception.getCause().getClass().getSimpleName());
        }
    }
}
