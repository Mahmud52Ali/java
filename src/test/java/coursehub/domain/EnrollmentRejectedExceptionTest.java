package coursehub.domain;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class EnrollmentRejectedExceptionTest {
    @Test
    void exposesIdentifiersAndReasonWithoutPuttingIdentifiersInText() {
        IOException cause = new IOException("private storage detail");
        EnrollmentRejectedException exception = new EnrollmentRejectedException(
                171717,
                808080,
                ReasonCode.COURSE_FULL,
                cause
        );

        assertEquals(171717, exception.studentId());
        assertEquals(808080, exception.courseId());
        assertEquals(ReasonCode.COURSE_FULL, exception.reasonCode());
        assertSame(cause, exception.getCause());
        assertFalse(exception.getMessage().contains("171717"));
        assertFalse(exception.toString().contains("808080"));
        assertFalse(exception.toString().contains("private storage detail"));
    }
}
