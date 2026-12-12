package coursehub.imports;

import coursehub.domain.Course;

import java.util.List;

public record ImportReport(int processedRecords, List<Course> courses) {
    public ImportReport {
        courses = List.copyOf(courses);
    }
}
