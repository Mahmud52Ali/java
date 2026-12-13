package coursehub.practice6.time;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class StudyCalendar {
    private StudyCalendar() {
    }

    public static LocalDate moduleStart(LocalDate firstModule, int moduleIndex, Period interval) {
        if (moduleIndex < 0) {
            throw new IllegalArgumentException("Номер модуля не может быть отрицательным");
        }
        return firstModule.plus(interval.multipliedBy(moduleIndex));
    }

    public static LocalDate lastStudyWeekday(LocalDate date) {
        LocalDate result = date;
        while (result.getDayOfWeek() == DayOfWeek.SATURDAY || result.getDayOfWeek() == DayOfWeek.SUNDAY) {
            result = result.minusDays(1);
        }
        return result;
    }

    public static boolean isLeapYear(LocalDate date) {
        return date.isLeapYear();
    }

    public static void runDemo() {
        System.out.println("\nЗадание 8. LocalDate и календарь");
        LocalDate start = LocalDate.of(2028, 2, 1);
        System.out.println("Начало третьего модуля: " + moduleStart(start, 2, Period.ofWeeks(2)));
        System.out.println("Последний учебный день до воскресенья: " + lastStudyWeekday(LocalDate.of(2028, 2, 6)));
        System.out.println("2028 високосный: " + isLeapYear(LocalDate.of(2028, 2, 29)));
    }

    public static void runPeriodDurationDemo() {
        System.out.println("\nЗадание 9. Period и Duration");
        ZonedDateTime beforeTransition = ZonedDateTime.of(2026, 3, 7, 12, 0, 0, 0, ZoneId.of("America/New_York"));
        System.out.println("Плюс календарный день: " + beforeTransition.plus(Period.ofDays(1)));
        System.out.println("Плюс 24 часа: " + beforeTransition.plus(Duration.ofHours(24)));
        System.out.println("Period подходит календарному сроку; Duration — измеряемому интервалу/timeout.");
    }
}
