package coursehub.demo;

import coursehub.resource.LoggingResource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class Task05Resources {
    private Task05Resources() {
    }

    public static void run() {
        System.out.println("\nЗадание 5. Try-with-resources");
        showResource(false, false);
        showResource(true, false);
        showResource(true, true);
    }

    private static void showResource(boolean failOnUse, boolean failOnClose) {
        List<String> events = new ArrayList<>();
        try (LoggingResource resource = new LoggingResource(events, failOnUse, failOnClose)) {
            resource.use();
        } catch (IOException exception) {
            System.out.println("События: " + events);
            System.out.println("Основная ошибка: " + exception.getMessage());
            System.out.println("Suppressed: " + exception.getSuppressed().length);
            return;
        }
        System.out.println("События: " + events);
    }
}
