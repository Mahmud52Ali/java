package coursehub.practice6;

import coursehub.practice6.domain.CourseTitle;
import coursehub.practice6.domain.Money;
import coursehub.practice6.domain.PricingService;
import coursehub.practice6.numbers.DecimalDemo;
import coursehub.practice6.numbers.DiscountAllocator;
import coursehub.practice6.numbers.IntegerPolicy;
import coursehub.practice6.numbers.RandomSampleService;
import coursehub.practice6.strings.CourseCode;
import coursehub.practice6.strings.ReportBuilder;
import coursehub.practice6.strings.StringIdentityDemo;
import coursehub.practice6.time.DateParser;
import coursehub.practice6.time.LocalDateTimeResolver;
import coursehub.practice6.time.StudyCalendar;
import coursehub.practice6.time.WebinarSchedule;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        StringIdentityDemo.run();
        ReportBuilder.run();
        CourseCode.runDemo();
        IntegerPolicy.run();
        DecimalDemo.run();
        DiscountAllocator.runDemo();
        RandomSampleService.runDemo();
        StudyCalendar.runDemo();
        StudyCalendar.runPeriodDurationDemo();
        DateParser.runDemo();
        WebinarSchedule.runDemo();
        LocalDateTimeResolver.runDemo();
        CourseTitle.runDemo();
        Money.runDemo();
        PricingService.runDemo();
    }
}
