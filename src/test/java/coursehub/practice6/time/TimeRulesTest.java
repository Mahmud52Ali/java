package coursehub.practice6.time;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeRulesTest {
    @Test
    void calendarCalculationsPreserveLocalDateValues() {
        LocalDate start = LocalDate.of(2028, 2, 1);
        assertEquals(LocalDate.of(2028, 2, 29), StudyCalendar.moduleStart(start, 2, Period.ofWeeks(2)));
        assertEquals(LocalDate.of(2028, 2, 4), StudyCalendar.lastStudyWeekday(LocalDate.of(2028, 2, 6)));
        assertTrue(StudyCalendar.isLeapYear(LocalDate.of(2028, 2, 29)));
        assertEquals(LocalDate.of(2028, 2, 1), start);
    }

    @Test
    void calendarDayAndTwentyFourHoursDifferAcrossDst() {
        ZoneId zone = ZoneId.of("America/New_York");
        var start = LocalDateTime.of(2026, 3, 7, 12, 0).atZone(zone);
        var calendarNext = start.plus(Period.ofDays(1));
        var elapsedNext = start.plus(Duration.ofHours(24));
        assertEquals(12, calendarNext.getHour());
        assertEquals(13, elapsedNext.getHour());
        assertEquals(Duration.ofHours(23), Duration.between(start.toInstant(), calendarNext.toInstant()));
        assertEquals(Duration.ofHours(24), Duration.between(start.toInstant(), elapsedNext.toInstant()));
    }

    @Test
    void strictDateParserAcceptsLeapDayAndPreservesFailureCause() {
        assertEquals(LocalDate.of(2028, 2, 29), DateParser.parse("startDate", "29.02.2028"));
        InvalidDateFieldException exception = assertThrows(InvalidDateFieldException.class,
                () -> DateParser.parse("startDate", "29.02.2027"));
        assertEquals("startDate", exception.field());
        assertEquals("29.02.2027", exception.input());
        assertTrue(exception.getCause() instanceof java.time.format.DateTimeParseException);
        assertThrows(InvalidDateFieldException.class, () -> DateParser.parse("startDate", "01.03.2028 extra"));
    }

    @Test
    void instantDisplaysInZonesWithoutChangingTheStoredMoment() {
        Instant instant = Instant.parse("2026-10-25T01:30:00Z");
        WebinarSchedule schedule = new WebinarSchedule(instant);
        assertEquals(instant, schedule.displayIn(ZoneId.of("Europe/Berlin")).toInstant());
        assertEquals(instant, schedule.displayIn(ZoneId.of("Asia/Novosibirsk")).toInstant());
        assertEquals(instant, schedule.startsAt());
    }

    @Test
    void dstGapIsEitherRejectedOrShiftedByTheGap() {
        ZoneId zone = ZoneId.of("America/New_York");
        LocalDateTime missing = LocalDateTime.of(2026, 3, 8, 2, 30);
        assertThrows(InvalidLocalTimeException.class,
                () -> LocalDateTimeResolver.resolve(missing, zone, LocalDateTimeResolver.GapPolicy.REJECT));
        assertEquals(LocalDateTime.of(2026, 3, 8, 3, 30),
                LocalDateTimeResolver.resolve(missing, zone, LocalDateTimeResolver.GapPolicy.SHIFT_FORWARD).toLocalDateTime());
    }

    @Test
    void repeatedDstTimeUsesEarlierOffsetDeterministically() {
        var repeated = LocalDateTime.of(2026, 11, 1, 1, 30);
        var result = LocalDateTimeResolver.resolve(repeated, ZoneId.of("America/New_York"),
                LocalDateTimeResolver.GapPolicy.REJECT);
        assertEquals(ZoneOffset.ofHours(-4), result.getOffset());
    }

    @Test
    void zonedDateTimeDistinguishesElapsedHourFromCalendarDay() {
        ZoneId zone = ZoneId.of("America/New_York");
        ZonedDateTime beforeTransition = ZonedDateTime.of(2026, 3, 8, 1, 30, 0, 0, zone);
        assertEquals(LocalTime.of(3, 30), beforeTransition.plusHours(1).toLocalTime());
        assertEquals(LocalDateTime.of(2026, 3, 9, 1, 30), beforeTransition.plusDays(1).toLocalDateTime());
    }
}
