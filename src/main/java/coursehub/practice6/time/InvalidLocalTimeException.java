package coursehub.practice6.time;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class InvalidLocalTimeException extends IllegalArgumentException {
    private final LocalDateTime localDateTime;
    private final ZoneId zone;

    public InvalidLocalTimeException(LocalDateTime localDateTime, ZoneId zone) {
        super("Локальное время " + localDateTime + " не существует в зоне " + zone);
        this.localDateTime = localDateTime;
        this.zone = zone;
    }

    public LocalDateTime localDateTime() {
        return localDateTime;
    }

    public ZoneId zone() {
        return zone;
    }
}
