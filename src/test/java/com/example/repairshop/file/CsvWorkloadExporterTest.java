package com.example.repairshop.file;

import com.example.repairshop.application.WorkloadReport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static com.example.repairshop.domain.TicketStatus.IN_PROGRESS;
import static com.example.repairshop.domain.TicketStatus.ISSUED;
import static com.example.repairshop.domain.TicketStatus.READY;
import static com.example.repairshop.domain.TicketStatus.RECEIVED;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvWorkloadExporterTest {
    @TempDir
    Path directory;

    @Test
    void updatesAnExistingReportInTheDocumentedFormat() throws IOException {
        var exporter = new CsvWorkloadExporter(directory.toString());
        exporter.export(report(1));
        exporter.export(report(2));

        assertEquals("""
                metric,count
                RECEIVED,2
                IN_PROGRESS,0
                READY,0
                ISSUED,0
                OVERDUE,1
                """, Files.readString(directory.resolve("workload.csv")));
    }

    @Test
    void failedAtomicMoveLeavesThePublishedFileAvailable() throws IOException {
        var exporter = new CsvWorkloadExporter(directory.toString());
        exporter.export(report(1));
        byte[] previous = exporter.readPublished().orElseThrow();

        var unsupportedMove = new CsvWorkloadExporter(directory.toString()) {
            @Override
            void publish(Path temporary, Path target) throws IOException {
                assertEquals(directory, temporary.getParent());
                throw new AtomicMoveNotSupportedException(temporary.toString(), target.toString(), "Test filesystem");
            }
        };
        assertThrows(AtomicMoveNotSupportedException.class, () -> unsupportedMove.export(report(2)));
        assertArrayEquals(previous, unsupportedMove.readPublished().orElseThrow());
        try (var entries = Files.list(directory)) {
            assertEquals(List.of("workload.csv"), entries.map(path -> path.getFileName().toString()).toList());
        }
    }

    private static WorkloadReport report(long received) {
        return new WorkloadReport(Map.of(RECEIVED, received, IN_PROGRESS, 0L, READY, 0L, ISSUED, 0L), 1);
    }
}
