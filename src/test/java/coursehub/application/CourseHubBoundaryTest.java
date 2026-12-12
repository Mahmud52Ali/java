package coursehub.application;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;
import coursehub.domain.CourseStatus;
import coursehub.domain.DomainValidationException;
import coursehub.domain.EnrollmentRejectedException;
import coursehub.domain.EnrollmentService;
import coursehub.domain.EnrollmentStore;
import coursehub.domain.ReasonCode;
import coursehub.domain.StorageException;
import coursehub.imports.CourseImporter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseHubBoundaryTest {
    private record RejectionCase(
            String name,
            Course course,
            boolean prerequisiteCompleted,
            boolean seedExistingEnrollment,
            long studentId,
            PublicErrorCode expected
    ) {
    }

    static Stream<RejectionCase> publicRejectionCases() {
        return Stream.of(
                new RejectionCase("closed", new Course(101, new CourseCode("JAVA-101"), "Java", 32, CourseStatus.CLOSED, 1, null), true, false, 17, PublicErrorCode.COURSE_NOT_OPEN),
                new RejectionCase("full", new Course(101, new CourseCode("JAVA-101"), "Java", 32, CourseStatus.OPEN, 0, null), true, false, 17, PublicErrorCode.COURSE_FULL),
                new RejectionCase("prerequisite", new Course(101, new CourseCode("JAVA-101"), "Java", 32, CourseStatus.OPEN, 1, new CourseCode("SQL-101")), false, false, 17, PublicErrorCode.PREREQUISITE_REQUIRED),
                new RejectionCase("duplicate", new Course(101, new CourseCode("JAVA-101"), "Java", 32, CourseStatus.OPEN, 2, null), true, true, 17, PublicErrorCode.ALREADY_ENROLLED)
        );
    }

    @ParameterizedTest(name = "{0} maps to a stable public code")
    @MethodSource("publicRejectionCases")
    void mapsExpectedEnrollmentRejections(RejectionCase rejection) throws Exception {
        EnrollmentService service = new EnrollmentService();
        if (rejection.seedExistingEnrollment()) {
            service.enroll(rejection.studentId(), rejection.course(), true);
        }
        CourseHubBoundary boundary = boundary(service, new ArrayList<>());

        PublicResult<Course> result = boundary.enroll(
                rejection.studentId(),
                rejection.course(),
                rejection.prerequisiteCompleted()
        );

        assertFalse(result.success());
        assertEquals(rejection.expected(), result.errorCode());
    }

    @Test
    void mapsDomainValidationToInvalidRequest() {
        Course course = openCourse();
        CourseHubBoundary boundary = boundary(new EnrollmentService(), new ArrayList<>());

        PublicResult<Course> result = boundary.enroll(0, course, true);

        assertEquals(PublicErrorCode.INVALID_REQUEST, result.errorCode());
        assertTrue(course.studentIds().isEmpty());
    }

    @Test
    void mapsInfrastructureFailureAndKeepsCauseForInternalLogging() {
        IOException cause = new IOException("database unavailable");
        List<Throwable> internalErrors = new ArrayList<>();
        EnrollmentStore failingStore = (studentId, courseId) -> {
            throw new StorageException("persistence failed", cause);
        };
        CourseHubBoundary boundary = boundary(new EnrollmentService(failingStore), internalErrors);
        Course course = openCourse();

        PublicResult<Course> result = boundary.enroll(17, course, true);

        assertEquals(PublicErrorCode.SERVICE_UNAVAILABLE, result.errorCode());
        assertTrue(course.studentIds().isEmpty());
        assertEquals(1, internalErrors.size());
        assertInstanceOf(StorageException.class, internalErrors.get(0));
        assertEquals(cause, internalErrors.get(0).getCause());
    }

    @Test
    void doesNotHideProgrammingErrorsWithCatchAll() {
        EnrollmentStore brokenStore = (studentId, courseId) -> {
            throw new IllegalStateException("programming defect");
        };
        CourseHubBoundary boundary = boundary(new EnrollmentService(brokenStore), new ArrayList<>());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> boundary.enroll(17, openCourse(), true)
        );

        assertEquals("programming defect", exception.getMessage());
    }

    @Test
    void mapsMalformedImportToStableCodeAndLogsCauseChain() {
        List<Throwable> internalErrors = new ArrayList<>();
        CourseHubBoundary boundary = boundary(new EnrollmentService(), internalErrors);

        PublicResult<?> result = boundary.importCourses(new StringReader("JAVA-101,Java,wrong\n"));

        assertEquals(PublicErrorCode.IMPORT_REJECTED, result.errorCode());
        assertEquals(1, internalErrors.size());
        assertEquals("Ошибка импорта записи 1", internalErrors.get(0).getMessage());
        assertInstanceOf(NumberFormatException.class, internalErrors.get(0).getCause());
    }

    @Test
    void mapsReaderFailureToServiceUnavailable() {
        List<Throwable> internalErrors = new ArrayList<>();
        CourseHubBoundary boundary = boundary(new EnrollmentService(), internalErrors);
        Reader failingReader = new Reader() {
            @Override
            public int read(char[] buffer, int offset, int length) throws IOException {
                throw new IOException("source unavailable");
            }

            @Override
            public void close() {
            }
        };

        PublicResult<?> result = boundary.importCourses(failingReader);

        assertEquals(PublicErrorCode.SERVICE_UNAVAILABLE, result.errorCode());
        assertInstanceOf(IOException.class, internalErrors.get(0));
        assertEquals("source unavailable", internalErrors.get(0).getMessage());
    }

    @Test
    void successfulEnrollmentReturnsCourseAndStableSuccessCode() {
        Course course = openCourse();
        CourseHubBoundary boundary = boundary(new EnrollmentService(), new ArrayList<>());

        PublicResult<Course> result = boundary.enroll(17, course, true);

        assertTrue(result.success());
        assertEquals(PublicErrorCode.NONE, result.errorCode());
        assertEquals(course, result.value());
        assertTrue(course.studentIds().contains(17L));
    }

    @Test
    void successfulImportReturnsReport() {
        CourseHubBoundary boundary = boundary(new EnrollmentService(), new ArrayList<>());

        PublicResult<?> result = boundary.importCourses(new StringReader("JAVA-101,Java,32\n"));

        assertTrue(result.success());
        assertEquals(PublicErrorCode.NONE, result.errorCode());
    }

    private static CourseHubBoundary boundary(EnrollmentService service, List<Throwable> internalErrors) {
        return new CourseHubBoundary(service, new CourseImporter(), internalErrors::add);
    }

    private static Course openCourse() {
        return new Course(101, new CourseCode("JAVA-101"), "Java", 32);
    }
}
