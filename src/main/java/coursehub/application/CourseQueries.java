package coursehub.application;

import coursehub.domain.Course;
import coursehub.imports.CourseImportException;
import coursehub.imports.CourseImporter;
import coursehub.result.Result;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class CourseQueries {
    private final CourseImporter importer;

    public CourseQueries(CourseImporter importer) {
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    public Optional<Course> findCourse(Map<Long, Course> courses, long courseId) {
        return Optional.ofNullable(courses.get(courseId));
    }

    public Result<Course> parseCourse(String line, int recordNumber) {
        try {
            return Result.success(importer.parseRecord(line, recordNumber));
        } catch (CourseImportException exception) {
            return Result.failure("Запись " + exception.recordNumber() + " содержит некорректные данные");
        } catch (IllegalArgumentException exception) {
            return Result.failure("Код или структура записи некорректны");
        }
    }

    public BigDecimal calculatePrice(int hours, BigDecimal hourlyRate) {
        Objects.requireNonNull(hourlyRate, "hourlyRate");
        if (hours < 0 || hourlyRate.signum() < 0) {
            throw new IllegalArgumentException("Часы и ставка не могут быть отрицательными");
        }
        return hourlyRate.multiply(BigDecimal.valueOf(hours));
    }
}
