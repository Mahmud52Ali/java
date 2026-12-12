package coursehub.imports;

import coursehub.domain.Course;
import coursehub.domain.DomainValidationException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CourseImporter {
    private final CourseRecordParser parser;
    private List<Course> publishedCourses = List.of();
    private int processedRecords;

    public CourseImporter() {
        this(new CourseRecordParser());
    }

    public CourseImporter(CourseRecordParser parser) {
        this.parser = Objects.requireNonNull(parser, "parser");
    }

    public Course parseRecord(String line, int recordNumber) throws CourseImportException {
        if (recordNumber <= 0) {
            throw new IllegalArgumentException("Номер записи должен быть положительным");
        }
        try {
            return parser.parse(line);
        } catch (NumberFormatException exception) {
            throw new CourseImportException(recordNumber, exception);
        } catch (DomainValidationException exception) {
            throw new CourseImportException(recordNumber, exception);
        } catch (IllegalArgumentException exception) {
            throw new CourseImportException(recordNumber, exception);
        }
    }

    public ImportReport importFrom(Reader source) throws CourseImportException, IOException {
        Objects.requireNonNull(source, "source");
        publishedCourses = List.of();
        processedRecords = 0;
        List<Course> pendingCourses = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(source)) {
            String line;
            while ((line = reader.readLine()) != null) {
                int recordNumber = processedRecords + 1;
                Course course = parseRecord(line, recordNumber);
                pendingCourses.add(course);
                processedRecords++;
            }
        }

        publishedCourses = List.copyOf(pendingCourses);
        return new ImportReport(processedRecords, publishedCourses);
    }

    public int processedRecords() {
        return processedRecords;
    }

    public List<Course> publishedCourses() {
        return publishedCourses;
    }
}
