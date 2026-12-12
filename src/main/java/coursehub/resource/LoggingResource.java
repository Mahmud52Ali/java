package coursehub.resource;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public final class LoggingResource implements AutoCloseable {
    private final List<String> events;
    private final boolean failOnUse;
    private final boolean failOnClose;

    public LoggingResource(List<String> events, boolean failOnUse, boolean failOnClose) {
        this.events = Objects.requireNonNull(events, "events");
        this.failOnUse = failOnUse;
        this.failOnClose = failOnClose;
        events.add("open");
    }

    public void use() throws IOException {
        events.add("use");
        if (failOnUse) {
            throw new IOException("Ошибка работы ресурса");
        }
    }

    @Override
    public void close() throws IOException {
        events.add("close");
        if (failOnClose) {
            throw new IOException("Ошибка закрытия ресурса");
        }
    }
}
