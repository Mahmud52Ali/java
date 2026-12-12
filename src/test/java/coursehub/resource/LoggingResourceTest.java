package coursehub.resource;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingResourceTest {
    @Test
    void closesAfterSuccessfulUse() throws IOException {
        List<String> events = new ArrayList<>();

        try (LoggingResource resource = new LoggingResource(events, false, false)) {
            resource.use();
        }

        assertEquals(List.of("open", "use", "close"), events);
    }

    @Test
    void closesAfterUseFailure() {
        List<String> events = new ArrayList<>();

        IOException exception = assertThrows(IOException.class, () -> {
            try (LoggingResource resource = new LoggingResource(events, true, false)) {
                resource.use();
            }
        });

        assertEquals("Ошибка работы ресурса", exception.getMessage());
        assertEquals(List.of("open", "use", "close"), events);
        assertEquals(0, exception.getSuppressed().length);
    }

    @Test
    void suppressesCloseFailureWhenUseAlsoFails() {
        List<String> events = new ArrayList<>();

        IOException exception = assertThrows(IOException.class, () -> {
            try (LoggingResource resource = new LoggingResource(events, true, true)) {
                resource.use();
            }
        });

        assertEquals("Ошибка работы ресурса", exception.getMessage());
        assertEquals(1, exception.getSuppressed().length);
        assertEquals("Ошибка закрытия ресурса", exception.getSuppressed()[0].getMessage());
        assertEquals(List.of("open", "use", "close"), events);
    }
}
