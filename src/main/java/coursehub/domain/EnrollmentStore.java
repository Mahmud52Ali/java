package coursehub.domain;

public interface EnrollmentStore {
    void save(long studentId, long courseId) throws StorageException;
}
