package coursehub.imports;

import coursehub.domain.Course;
import coursehub.domain.CourseCode;

public final class CourseRecordParser {
    public Course parse(String line) {
        String[] columns = line.split(",", -1);
        if (columns.length != 3) {
            throw new IllegalArgumentException("Запись должна содержать код, название и часы");
        }
        CourseCode code = new CourseCode(columns[0]);
        String title = columns[1].trim();
        int hours = Integer.parseInt(columns[2].trim());
        return new Course(Math.abs((long) code.value().hashCode()) + 1, code, title, hours);
    }
}
