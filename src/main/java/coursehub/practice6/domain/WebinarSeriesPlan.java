package coursehub.practice6.domain;

import coursehub.practice6.time.LocalDateTimeResolver;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

public record WebinarSeriesPlan(
        LocalDate firstDate,
        int sessionCount,
        Period interval,
        LocalTime localStartTime,
        ZoneId organizerZone) {

    public WebinarSeriesPlan {
        Objects.requireNonNull(firstDate, "firstDate");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(localStartTime, "localStartTime");
        Objects.requireNonNull(organizerZone, "organizerZone");
        if (sessionCount < 1 || interval.isZero() || interval.isNegative()) {
            throw new IllegalArgumentException("Нужно положительное число занятий и интервал");
        }
    }

    public List<ZonedDateTime> sessions() {
        return IntStream.range(0, sessionCount)
                .mapToObj(index -> firstDate.plus(interval.multipliedBy(index)))
                .map(date -> LocalDateTimeResolver.resolve(
                        LocalDateTime.of(date, localStartTime), organizerZone,
                        LocalDateTimeResolver.GapPolicy.SHIFT_FORWARD))
                .toList();
    }
}
