package coursehub.practice6.time;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.zone.ZoneOffsetTransition;
import java.time.zone.ZoneRules;
import java.util.List;
import java.util.Objects;

public final class LocalDateTimeResolver {
    public enum GapPolicy {
        REJECT,
        SHIFT_FORWARD
    }

    private LocalDateTimeResolver() {
    }

    public static ZonedDateTime resolve(LocalDateTime localDateTime, ZoneId zone, GapPolicy gapPolicy) {
        Objects.requireNonNull(localDateTime, "localDateTime");
        Objects.requireNonNull(zone, "zone");
        Objects.requireNonNull(gapPolicy, "gapPolicy");
        ZoneRules rules = zone.getRules();
        List<ZoneOffset> offsets = rules.getValidOffsets(localDateTime);
        if (offsets.size() == 1) {
            return ZonedDateTime.ofStrict(localDateTime, offsets.getFirst(), zone);
        }
        if (offsets.size() == 2) {
            return ZonedDateTime.ofStrict(localDateTime, offsets.getFirst(), zone);
        }
        ZoneOffsetTransition transition = rules.getTransition(localDateTime);
        if (gapPolicy == GapPolicy.REJECT) {
            throw new InvalidLocalTimeException(localDateTime, zone);
        }
        return localDateTime.plus(transition.getDuration()).atZone(zone);
    }

    public static void runDemo() {
        System.out.println("\nЗадание 12. Переход на летнее время");
        ZoneId zone = ZoneId.of("America/New_York");
        LocalDateTime gap = LocalDateTime.of(2026, 3, 8, 2, 30);
        System.out.println("02:30 в весеннем DST: " + resolve(gap, zone, GapPolicy.SHIFT_FORWARD));
        LocalDateTime overlap = LocalDateTime.of(2026, 11, 1, 1, 30);
        System.out.println("Повторённое 01:30: " + resolve(overlap, zone, GapPolicy.REJECT));
        ZonedDateTime beforeGap = ZonedDateTime.of(2026, 3, 8, 1, 30, 0, 0, zone);
        System.out.println("Прибавить час: " + beforeGap.plusHours(1));
        System.out.println("Прибавить календарный день: " + beforeGap.plusDays(1));
        System.out.println("Политика расписания: несуществующее время сдвигается вперёд на длину DST-разрыва.");
    }
}
