package coursehub.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseTest {
    @Test
    void completeHoursAddsHoursToCourseProgress() {
        Course course = new Course(101, new CourseCode("JAVA-101"), "Java", 32);

        int completedHours = course.completeHours(4);

        assertEquals(4, completedHours);
        assertEquals(28, course.remainingHours());
        assertFalse(course.isCompleted());
    }

    @ParameterizedTest(name = "duration={0}, accepted={1}")
    @CsvSource({"0, false", "1, true", "300, true", "301, false"})
    void durationHoursUsesInclusiveLimits(int hours, boolean accepted) {
        if (accepted) {
            assertDoesNotThrow(() -> new Course(101, new CourseCode("JAVA-101"), "Java", hours));
        } else {
            assertThrows(
                    DomainValidationException.class,
                    () -> new Course(101, new CourseCode("JAVA-101"), "Java", hours)
            );
        }
    }

    @Test
    void failedCompletionDoesNotChangeProgress() {
        Course course = new Course(101, new CourseCode("JAVA-101"), "Java", 8);
        course.completeHours(6);

        assertThrows(IllegalArgumentException.class, () -> course.completeHours(3));

        assertEquals(6, course.completedHours());
        assertEquals(2, course.remainingHours());
    }

    @Test
    void zeroCompletionIsRejectedWithoutChangingProgress() {
        Course course = new Course(101, new CourseCode("JAVA-101"), "Java", 8);

        assertThrows(IllegalArgumentException.class, () -> course.completeHours(0));

        assertEquals(0, course.completedHours());
    }

    @Test
    void blankTitleIsDomainValidationFailure() {
        assertThrows(
                DomainValidationException.class,
                () -> new Course(101, new CourseCode("JAVA-101"), "   ", 8)
        );
    }
}
