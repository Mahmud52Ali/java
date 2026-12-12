package coursehub.application;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;
import coursehub.imports.CourseImporter;
import coursehub.result.Result;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseQueriesTest {
    @Test
    void findCourseUsesOptionalForOrdinaryAbsence() {
        Course course = new Course(101, new CourseCode("JAVA-101"), "Java", 32);
        CourseQueries queries = new CourseQueries(new CourseImporter());

        Optional<Course> found = queries.findCourse(Map.of(101L, course), 101);
        Optional<Course> missing = queries.findCourse(Map.of(101L, course), 999);

        assertTrue(found.isPresent());
        assertEquals(course, found.orElseThrow());
        assertTrue(missing.isEmpty());
    }

    @Test
    void parseCourseReturnsTypedSuccessOrExpectedFailure() {
        CourseQueries queries = new CourseQueries(new CourseImporter());

        Result<Course> valid = queries.parseCourse("JAVA-101,Java,32", 1);
        Result<Course> invalid = queries.parseCourse("JAVA-101,Java,wrong", 2);

        assertTrue(valid.isSuccess());
        assertEquals(new CourseCode("JAVA-101"), valid.value().code());
        assertFalse(invalid.isSuccess());
        assertEquals("Запись 2 содержит некорректные данные", invalid.error());
        assertThrows(IllegalStateException.class, invalid::value);
    }

    @Test
    void calculatePriceReturnsValueAndRejectsNegativeArguments() {
        CourseQueries queries = new CourseQueries(new CourseImporter());

        assertEquals(new BigDecimal("750"), queries.calculatePrice(3, new BigDecimal("250")));
        assertThrows(IllegalArgumentException.class, () -> queries.calculatePrice(-1, BigDecimal.TEN));
    }
}
