package coursehub.practice6.time;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;

public record WebinarSchedule(Instant startsAt) {
    public WebinarSchedule {
        Objects.requireNonNull(startsAt, "startsAt");
    }

    public ZonedDateTime displayIn(ZoneId zone) {
        return startsAt.atZone(Objects.requireNonNull(zone, "zone"));
    }

    public static void runDemo() {
        System.out.println("\nЗадание 11. Instant и зона пользователя");
        WebinarSchedule schedule = new WebinarSchedule(Instant.parse("2026-10-25T01:30:00Z"));
        for (ZoneId zone : List.of(ZoneId.of("Europe/Berlin"), ZoneId.of("America/New_York"), ZoneId.of("Asia/Novosibirsk"))) {
            System.out.println(zone + ": " + schedule.displayIn(zone));
        }
    }
}
