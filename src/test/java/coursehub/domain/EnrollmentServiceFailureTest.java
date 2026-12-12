package coursehub.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnrollmentServiceFailureTest {
    @Test
    void rejectedEnrollmentHasStableDetailsAndLeavesCourseUnchanged() {
        Course fullCourse = new Course(
                101,
                new CourseCode("JAVA-101"),
                "Java",
                32,
                CourseStatus.OPEN,
                0,
                null
        );
        EnrollmentService service = new EnrollmentService();

        EnrollmentRejectedException exception = assertThrows(
                EnrollmentRejectedException.class,
                () -> service.enroll(1717, fullCourse, true)
        );

        assertEquals(ReasonCode.COURSE_FULL, exception.reasonCode());
        assertEquals(1717, exception.studentId());
        assertEquals(101, exception.courseId());
        assertEquals("Зачисление отклонено: COURSE_FULL", exception.getMessage());
        assertFalse(fullCourse.studentIds().contains(1717L));
        assertEquals(0, fullCourse.studentIds().size());
    }
}
