package coursehub.practice6.strings;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CourseCodeTest {
    @Test
    void parsesGroupsFromCompleteCode() {
        CourseCode code = CourseCode.parse("JAVA-101");
        assertEquals("JAVA", code.prefix());
        assertEquals("101", code.number());
        assertEquals("JAVA-101", code.value());
    }

    @Test
    void acceptsSupportedLengthBoundaries() {
        assertEquals("AB-00", CourseCode.parse("AB-00").value());
        assertEquals("ABCDEF-1234", CourseCode.parse("ABCDEF-1234").value());
    }

    @Test
    void rejectsPartialUnicodeWhitespaceAndCaseVariants() {
        for (String value : new String[]{"JAVA-101x", "JAVA -101", "java-101", "JAVÉ-101", "ＪＡＶＡ-101", "JAVA-１２３", "JAVA-1"}) {
            assertThrows(IllegalArgumentException.class, () -> CourseCode.parse(value), value);
        }
    }
}
