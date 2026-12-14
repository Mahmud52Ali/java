package com.example.repairshop.file;

import com.example.repairshop.application.WorkloadReport;
import com.example.repairshop.domain.TicketStatus;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

@Component
public class CsvWorkloadExporter {
    public static final String FILE_NAME = "workload.csv";

    private final Path directory;

    public CsvWorkloadExporter(@Value("${repair.reports.directory}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public void export(WorkloadReport report) throws IOException {
        var csv = new StringBuilder("metric,count\n");
        for (TicketStatus status : TicketStatus.values()) {
            csv.append(status).append(',').append(report.byStatus().get(status)).append('\n');
        }
        csv.append("OVERDUE,").append(report.overdueCount()).append('\n');

        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, "workload-", ".tmp");
        try {
            Files.writeString(temporary, csv, UTF_8);
            publish(temporary, directory.resolve(FILE_NAME));
        } catch (IOException failure) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    public Optional<byte[]> readPublished() throws IOException {
        try {
            return Optional.of(Files.readAllBytes(directory.resolve(FILE_NAME)));
        } catch (NoSuchFileException ex) {
            return Optional.empty();
        }
    }

    void publish(Path temporary, Path target) throws IOException {
        Files.move(temporary, target, ATOMIC_MOVE, REPLACE_EXISTING);
    }
}
