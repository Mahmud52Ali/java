package coursehub.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CourseCodeTest {
    @ParameterizedTest(name = "'{0}' normalizes to '{1}'")
    @CsvSource({"java-101, JAVA-101", "' sql-20 ', SQL-20", "'Py-2026', PY-2026"})
    void normalizesValidCodes(String input, String expected) {
        assertEquals(expected, new CourseCode(input).value());
    }

    @ParameterizedTest(name = "'{0}' is rejected")
    @ValueSource(strings = {"", "A-1", "JAVA_101", "TOOLONG-101", "JAVA-12345"})
    void rejectsInvalidCodes(String input) {
        assertThrows(IllegalArgumentException.class, () -> new CourseCode(input));
    }
}
