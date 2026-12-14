package com.example.repairshop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        args = "--repair.sla.urgent=4h")
class RepairShopIntegrationTest {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private static final JsonMapper JSON = new JsonMapper();

    @LocalServerPort
    private int port;

    @TempDir
    static Path reportDirectory;

    @DynamicPropertySource
    static void reportDirectory(DynamicPropertyRegistry registry) {
        registry.add("repair.reports.directory", () -> reportDirectory.toString());
    }

    @Test
    void createsAndReadsTicketsWithAnOverriddenUrgentSla() throws Exception {
        var urgent = receive("URGENT");
        var normal = receive("NORMAL");

        assertEquals(Duration.ofHours(4), repairTime(JSON.readTree(urgent.body())));
        assertEquals(Duration.ofHours(48), repairTime(JSON.readTree(normal.body())));
        String path = urgent.headers().firstValue("Location").orElseThrow();
        var stored = request("GET", path, null);
        assertEquals(200, stored.statusCode());
        assertEquals(JSON.readTree(urgent.body()), JSON.readTree(stored.body()));
    }

    @Test
    void exactlyOneOfTwoConcurrentAssignmentsWins() throws Exception {
        String path = receive("NORMAL").headers().firstValue("Location").orElseThrow();
        var start = new CyclicBarrier(2);
        var executor = Executors.newVirtualThreadPerTaskExecutor();
        try {
            var first = executor.submit(() -> assignAtBarrier(start, path, 1));
            var second = executor.submit(() -> assignAtBarrier(start, path, 2));
            var responses = List.of(first.get(10, SECONDS), second.get(10, SECONDS));

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactlyInAnyOrder(200, 409);
            int winner = responses.getFirst().statusCode() == 200 ? 1 : 2;
            JsonNode success = JSON.readTree(responses.get(winner - 1).body());
            JsonNode rejected = JSON.readTree(responses.get(2 - winner).body());
            assertEquals(winner, success.path("technicianId").asInt());
            assertEquals("INVALID_TRANSITION", rejected.path("code").asString());

            var persisted = request("GET", path, null);
            assertEquals(200, persisted.statusCode());
            assertEquals(success, JSON.readTree(persisted.body()));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void publishesCsvAndMakesThePublishedFileAvailableOverHttp() throws Exception {
        var missing = request("GET", "/reports/workload/csv", null);
        assertEquals(404, missing.statusCode());
        assertEquals("REPORT_NOT_FOUND", JSON.readTree(missing.body()).path("code").asString());

        assertEquals(204, request("POST", "/reports/workload/csv", null).statusCode());
        var download = request("GET", "/reports/workload/csv", null);
        assertEquals(200, download.statusCode());
        assertEquals("attachment; filename=\"workload.csv\"",
                download.headers().firstValue("Content-Disposition").orElseThrow());
        assertThat(download.body()).startsWith("metric,count\nRECEIVED,").endsWith("OVERDUE,1\n");
        assertEquals(Files.readString(reportDirectory.resolve("workload.csv")), download.body());
    }

    private HttpResponse<String> assignAtBarrier(CyclicBarrier start, String path, int technicianId) throws Exception {
        start.await(5, SECONDS);
        return request("PATCH", path + "/status",
                """
                        {"status":"IN_PROGRESS","technicianId":%d}
                        """.formatted(technicianId));
    }

    private HttpResponse<String> receive(String priority) throws Exception {
        var created = request("POST", "/tickets",
                """
                        {"deviceName":"Laptop","issueDescription":"Does not turn on","priority":"%s"}
                        """.formatted(priority));
        assertEquals(201, created.statusCode(), created.body());
        return created;
    }

    private HttpResponse<String> request(String method, String path, String json) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5));
        if (json == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(json));
        }
        return HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static Duration repairTime(JsonNode ticket) {
        return Duration.between(Instant.parse(ticket.path("receivedAt").asString()),
                Instant.parse(ticket.path("deadline").asString()));
    }
}
