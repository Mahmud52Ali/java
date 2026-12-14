package com.example.repairshop.web;

import com.example.repairshop.application.TicketService;
import com.example.repairshop.application.WorkloadReport;
import com.example.repairshop.file.CsvWorkloadExporter;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/reports")
class ReportController {
    private final TicketService service;
    private final CsvWorkloadExporter exporter;

    ReportController(TicketService service, CsvWorkloadExporter exporter) {
        this.service = service;
        this.exporter = exporter;
    }

    @GetMapping("/workload")
    WorkloadReport workload() {
        return service.workload();
    }

    @PostMapping("/workload/csv")
    ResponseEntity<Void> export() throws IOException {
        exporter.export(service.workload());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/workload/csv")
    ResponseEntity<byte[]> download() throws IOException {
        byte[] csv = exporter.readPublished().orElseThrow(ReportNotFoundException::new);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + CsvWorkloadExporter.FILE_NAME + "\"")
                .body(csv);
    }

    static class ReportNotFoundException extends RuntimeException {
    }
}
