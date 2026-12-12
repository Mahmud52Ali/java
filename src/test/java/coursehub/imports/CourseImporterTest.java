package coursehub.imports;

import coursehub.domain.Course;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseImporterTest {
    @Test
    void wrapsNumberFormatExceptionAtRecordBoundaryAndPreservesCause() {
        CourseImporter importer = new CourseImporter();

        CourseImportException exception = assertThrows(
                CourseImportException.class,
                () -> importer.parseRecord("JAVA-101,Java,wrong", 6)
        );

        assertEquals(6, exception.recordNumber());
        assertInstanceOf(NumberFormatException.class, exception.getCause());
    }

    @Test
    void publishesOnlyAfterSuccessfulReadAndClose() throws Exception {
        CourseImporter importer = new CourseImporter();

        ImportReport report = importer.importFrom(new StringReader("JAVA-101,Java,32\nSQL-101,SQL,16\n"));

        assertEquals(2, report.processedRecords());
        assertEquals(2, report.courses().size());
        assertEquals(report.courses(), importer.publishedCourses());
        assertEquals(2, importer.processedRecords());
    }

    @Test
    void keepsMalformedRecordPrimaryAndCloseFailureSuppressedWithoutPublishingPartialList() {
        CourseImporter importer = new CourseImporter();
        FailingCloseReader reader = new FailingCloseReader("JAVA-101,Java,32\nSQL-101,SQL,wrong\n");

        CourseImportException exception = assertThrows(CourseImportException.class, () -> importer.importFrom(reader));

        assertEquals(2, exception.recordNumber());
        assertInstanceOf(NumberFormatException.class, exception.getCause());
        assertEquals(1, exception.getSuppressed().length);
        assertInstanceOf(IOException.class, exception.getSuppressed()[0]);
        assertTrue(reader.closed);
        assertEquals(1, importer.processedRecords());
        assertTrue(importer.publishedCourses().isEmpty());
    }

    @Test
    void closeFailureAlonePreventsPublishingACompleteTemporaryList() {
        CourseImporter importer = new CourseImporter();
        FailingCloseReader reader = new FailingCloseReader("JAVA-101,Java,32\n");

        IOException exception = assertThrows(IOException.class, () -> importer.importFrom(reader));

        assertEquals("reader close failed", exception.getMessage());
        assertTrue(reader.closed);
        assertEquals(1, importer.processedRecords());
        assertTrue(importer.publishedCourses().isEmpty());
    }

    @Test
    void failedSecondImportClearsPreviouslyPublishedResult() throws Exception {
        CourseImporter importer = new CourseImporter();
        importer.importFrom(new StringReader("JAVA-101,Java,32\n"));
        assertEquals(1, importer.publishedCourses().size());

        assertThrows(CourseImportException.class, () -> importer.importFrom(new StringReader("JAVA-101,Java,nope\n")));

        assertTrue(importer.publishedCourses().isEmpty());
    }

    private static final class FailingCloseReader extends Reader {
        private final StringReader delegate;
        private boolean closed;

        private FailingCloseReader(String value) {
            delegate = new StringReader(value);
        }

        @Override
        public int read(char[] buffer, int offset, int length) throws IOException {
            return delegate.read(buffer, offset, length);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
            throw new IOException("reader close failed");
        }
    }
}
