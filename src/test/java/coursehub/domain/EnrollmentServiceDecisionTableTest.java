package coursehub.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnrollmentServiceDecisionTableTest {
    private record Case(
            String name,
            CourseStatus status,
            int capacity,
            CourseCode prerequisite,
            boolean prerequisiteCompleted,
            boolean seedDuplicate,
            ReasonCode expected
    ) {
    }

    static Stream<Case> decisionCases() {
        return Stream.of(
                new Case("draft course", CourseStatus.DRAFT, 1, null, true, false, ReasonCode.COURSE_NOT_OPEN),
                new Case("closed course", CourseStatus.CLOSED, 1, null, true, false, ReasonCode.COURSE_NOT_OPEN),
                new Case("no available seat", CourseStatus.OPEN, 0, null, true, false, ReasonCode.COURSE_FULL),
                new Case("missing prerequisite", CourseStatus.OPEN, 1, new CourseCode("JAVA-101"), false, false, ReasonCode.PREREQUISITE_REQUIRED),
                new Case("duplicate request", CourseStatus.OPEN, 2, null, true, true, ReasonCode.ALREADY_ENROLLED),
                new Case("all rules satisfied", CourseStatus.OPEN, 1, null, true, false, null)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("decisionCases")
    void appliesDecisionTable(Case decision) throws Exception {
        Course course = new Course(
                101,
                new CourseCode("SQL-101"),
                "SQL",
                16,
                decision.status(),
                decision.capacity(),
                decision.prerequisite()
        );
        EnrollmentService service = new EnrollmentService();
        if (decision.seedDuplicate()) {
            service.enroll(17, course, true);
        }

        if (decision.expected() == null) {
            service.enroll(18, course, decision.prerequisiteCompleted());
            assertEquals(1, course.studentIds().size());
            return;
        }

        long studentId = decision.seedDuplicate() ? 17 : 18;
        EnrollmentRejectedException exception = assertThrows(
                EnrollmentRejectedException.class,
                () -> service.enroll(studentId, course, decision.prerequisiteCompleted())
        );

        assertEquals(decision.expected(), exception.reasonCode());
        assertEquals(decision.seedDuplicate() ? 1 : 0, course.studentIds().size());
    }

    @org.junit.jupiter.api.Test
    void invalidStudentIdIsDomainValidationAndDoesNotEnroll() {
        Course course = new Course(101, new CourseCode("SQL-101"), "SQL", 16);
        EnrollmentService service = new EnrollmentService();

        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> service.enroll(0, course, true)
        );

        assertEquals(ValidationCode.INVALID_STUDENT_ID, exception.validationCode());
        assertEquals(0, course.studentIds().size());
    }

    @org.junit.jupiter.api.Test
    void storageFailureDoesNotPartiallyUpdateCourse() {
        Course course = new Course(101, new CourseCode("SQL-101"), "SQL", 16);
        StorageException failure = new StorageException("store unavailable", new java.io.IOException("offline"));
        EnrollmentService service = new EnrollmentService((studentId, courseId) -> {
            throw failure;
        });

        StorageException actual = assertThrows(StorageException.class, () -> service.enroll(17, course, true));

        assertEquals(failure, actual);
        assertEquals(0, course.studentIds().size());
    }
}
