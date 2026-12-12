package coursehub.domain;

import java.util.Objects;

public final class EnrollmentService {
    private final EnrollmentStore store;

    public EnrollmentService() {
        this((studentId, courseId) -> {
        });
    }

    public EnrollmentService(EnrollmentStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    public void enroll(long studentId, Course course, boolean prerequisiteCompleted)
            throws EnrollmentRejectedException, StorageException {
        Objects.requireNonNull(course, "course");
        course.validateEnrollment(studentId, prerequisiteCompleted);
        store.save(studentId, course.id());
        course.markEnrolled(studentId);
    }
}
