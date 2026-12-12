package coursehub.domain;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class Course {
    public static final int MIN_DURATION_HOURS = 1;
    public static final int MAX_DURATION_HOURS = 300;

    private final long id;
    private final CourseCode code;
    private final String title;
    private final int durationHours;
    private final CourseStatus status;
    private final int capacity;
    private final CourseCode prerequisite;
    private final Set<Long> studentIds = new LinkedHashSet<>();
    private int completedHours;

    public Course(long id, CourseCode code, String title, int durationHours) {
        this(id, code, title, durationHours, CourseStatus.OPEN, 10, null);
    }

    public Course(
            long id,
            CourseCode code,
            String title,
            int durationHours,
            CourseStatus status,
            int capacity,
            CourseCode prerequisite
    ) {
        if (id <= 0 || capacity < 0 || durationHours < MIN_DURATION_HOURS || durationHours > MAX_DURATION_HOURS) {
            throw new DomainValidationException(ValidationCode.INVALID_COURSE_DATA, "Некорректные данные курса");
        }
        this.code = Objects.requireNonNull(code, "code");
        this.title = Objects.requireNonNull(title, "title").trim();
        if (this.title.isEmpty()) {
            throw new DomainValidationException(ValidationCode.INVALID_COURSE_DATA, "Название курса не задано");
        }
        this.status = Objects.requireNonNull(status, "status");
        this.id = id;
        this.durationHours = durationHours;
        this.capacity = capacity;
        this.prerequisite = prerequisite;
    }

    public long id() {
        return id;
    }

    public CourseCode code() {
        return code;
    }

    public String title() {
        return title;
    }

    public int durationHours() {
        return durationHours;
    }

    public int completedHours() {
        return completedHours;
    }

    public int remainingHours() {
        return durationHours - completedHours;
    }

    public boolean isCompleted() {
        return remainingHours() == 0;
    }

    public int completeHours(int hours) {
        if (hours <= 0 || hours > remainingHours()) {
            throw new IllegalArgumentException("Количество часов должно быть в пределах оставшейся длительности");
        }
        completedHours += hours;
        return completedHours;
    }

    public CourseStatus status() {
        return status;
    }

    public int capacity() {
        return capacity;
    }

    public int availableSeats() {
        return capacity - studentIds.size();
    }

    public CourseCode prerequisite() {
        return prerequisite;
    }

    public Set<Long> studentIds() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(studentIds));
    }

    void validateEnrollment(long studentId, boolean prerequisiteCompleted) throws EnrollmentRejectedException {
        if (studentId <= 0) {
            throw new DomainValidationException(ValidationCode.INVALID_STUDENT_ID, "Некорректный ID студента");
        }
        if (status != CourseStatus.OPEN) {
            throw rejected(studentId, ReasonCode.COURSE_NOT_OPEN);
        }
        if (studentIds.contains(studentId)) {
            throw rejected(studentId, ReasonCode.ALREADY_ENROLLED);
        }
        if (availableSeats() <= 0) {
            throw rejected(studentId, ReasonCode.COURSE_FULL);
        }
        if (prerequisite != null && !prerequisiteCompleted) {
            throw rejected(studentId, ReasonCode.PREREQUISITE_REQUIRED);
        }
    }

    void markEnrolled(long studentId) {
        studentIds.add(studentId);
    }

    private EnrollmentRejectedException rejected(long studentId, ReasonCode reasonCode) {
        return new EnrollmentRejectedException(studentId, id, reasonCode);
    }
}
