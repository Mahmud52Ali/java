package coursehub.application;

import coursehub.domain.Course;
import coursehub.domain.DomainValidationException;
import coursehub.domain.EnrollmentRejectedException;
import coursehub.domain.EnrollmentService;
import coursehub.domain.ReasonCode;
import coursehub.domain.StorageException;
import coursehub.imports.CourseImportException;
import coursehub.imports.CourseImporter;
import coursehub.imports.ImportReport;

import java.io.IOException;
import java.io.Reader;
import java.util.Objects;
import java.util.function.Consumer;

public final class CourseHubBoundary {
    private final EnrollmentService enrollmentService;
    private final CourseImporter importer;
    private final Consumer<Throwable> internalErrorSink;

    public CourseHubBoundary(
            EnrollmentService enrollmentService,
            CourseImporter importer,
            Consumer<Throwable> internalErrorSink
    ) {
        this.enrollmentService = Objects.requireNonNull(enrollmentService, "enrollmentService");
        this.importer = Objects.requireNonNull(importer, "importer");
        this.internalErrorSink = Objects.requireNonNull(internalErrorSink, "internalErrorSink");
    }

    public PublicResult<Course> enroll(long studentId, Course course, boolean prerequisiteCompleted) {
        try {
            enrollmentService.enroll(studentId, course, prerequisiteCompleted);
            return PublicResult.success(course);
        } catch (DomainValidationException exception) {
            return PublicResult.failure(PublicErrorCode.INVALID_REQUEST);
        } catch (EnrollmentRejectedException exception) {
            return PublicResult.failure(publicCode(exception.reasonCode()));
        } catch (StorageException exception) {
            internalErrorSink.accept(exception);
            return PublicResult.failure(PublicErrorCode.SERVICE_UNAVAILABLE);
        }
    }

    public PublicResult<ImportReport> importCourses(Reader reader) {
        try {
            return PublicResult.success(importer.importFrom(reader));
        } catch (CourseImportException exception) {
            internalErrorSink.accept(exception);
            return PublicResult.failure(PublicErrorCode.IMPORT_REJECTED);
        } catch (IOException exception) {
            internalErrorSink.accept(exception);
            return PublicResult.failure(PublicErrorCode.SERVICE_UNAVAILABLE);
        }
    }

    private PublicErrorCode publicCode(ReasonCode reasonCode) {
        if (reasonCode == ReasonCode.COURSE_NOT_OPEN) {
            return PublicErrorCode.COURSE_NOT_OPEN;
        }
        if (reasonCode == ReasonCode.COURSE_FULL) {
            return PublicErrorCode.COURSE_FULL;
        }
        if (reasonCode == ReasonCode.PREREQUISITE_REQUIRED) {
            return PublicErrorCode.PREREQUISITE_REQUIRED;
        }
        if (reasonCode == ReasonCode.ALREADY_ENROLLED) {
            return PublicErrorCode.ALREADY_ENROLLED;
        }
        throw new IllegalStateException("Неизвестный код отказа зачисления");
    }
}
