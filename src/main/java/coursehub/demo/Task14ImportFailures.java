package coursehub.demo;

import coursehub.imports.CourseImportException;
import coursehub.imports.CourseImporter;

import java.io.IOException;
import java.io.Reader;

public final class Task14ImportFailures {
    private Task14ImportFailures() {
    }

    public static void run() {
        System.out.println("\nЗадание 14. Импорт с двумя отказами");
        CourseImporter importer = new CourseImporter();
        FailingReader reader = new FailingReader("JAVA-101,Java,32\nSQL-101,SQL,ошибка\n");
        try {
            importer.importFrom(reader);
        } catch (CourseImportException exception) {
            System.out.println("Основная: запись " + exception.recordNumber() + ", cause=" + exception.getCause().getClass().getSimpleName());
            System.out.println("Suppressed close error: " + exception.getSuppressed().length);
            System.out.println("Обработано=" + importer.processedRecords() + ", опубликовано=" + importer.publishedCourses().size());
        } catch (IOException exception) {
            throw new IllegalStateException("Ожидалась ошибка формата записи", exception);
        }
    }

    private static final class FailingReader extends Reader {
        private final String value;
        private int position;

        private FailingReader(String value) {
            this.value = value;
        }

        @Override
        public int read(char[] buffer, int offset, int length) {
            if (position >= value.length()) {
                return -1;
            }
            int amount = Math.min(length, value.length() - position);
            value.getChars(position, position + amount, buffer, offset);
            position += amount;
            return amount;
        }

        @Override
        public void close() throws IOException {
            throw new IOException("Ошибка закрытия Reader");
        }
    }
}
