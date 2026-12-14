package com.example.repairshop.web;

import com.example.repairshop.application.TicketService;
import com.example.repairshop.memory.InMemoryTechnicianRepository;
import com.example.repairshop.memory.InMemoryTicketRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TicketController.class)
@Import({TicketMapper.class, JsonConfiguration.class, TicketWebTest.Fixtures.class})
class TicketWebTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void createsWithLocationAndAssignsAnExistingTechnician() throws Exception {
        String location = receiveTicket();
        mvc.perform(patch(location + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS","technicianId":1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.technicianId").value(1))
                .andExpect(jsonPath("$.deadline").value("2026-02-03T10:00:00Z"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{",
            "{\"issueDescription\":\"Broken\"}",
            "{\"deviceName\":\"Laptop\",\"issueDescription\":\"  \"}",
            "{\"deviceName\":42,\"issueDescription\":\"Broken\"}",
            "{\"deviceName\":\"Laptop\",\"issueDescription\":\"Broken\",\"priority\":\"HIGH\"}",
            "{\"deviceName\":\"Laptop\",\"issueDescription\":\"Broken\",\"priority\":0}"
    })
    void rejectsMalformedOrInvalidTicketRequests(String body) throws Exception {
        mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void rejectsUnknownStatusInFilterAndPatch() throws Exception {
        mvc.perform(get("/tickets").param("status", "DONE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        mvc.perform(patch("/tickets/999/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"DONE"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void validatesRequestBeforeLookingUpTheTicket() throws Exception {
        mvc.perform(patch("/tickets/999/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"READY","resolution":"  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        mvc.perform(patch("/tickets/999/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS","technicianId":999}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TICKET_NOT_FOUND"));
    }

    @Test
    void returnsNotFoundForAnUnknownTechnicianAndKeepsTheCurrentStatus() throws Exception {
        String location = receiveTicket();
        mvc.perform(patch(location + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS","technicianId":999}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TECHNICIAN_NOT_FOUND"));
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECEIVED"));
    }

    @Test
    void checksForAConflictBeforeLookingUpTheTechnician() throws Exception {
        String location = receiveTicket();
        mvc.perform(patch(location + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS","technicianId":1}
                                """))
                .andExpect(status().isOk());

        mvc.perform(patch(location + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS","technicianId":999}
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_TRANSITION"));
    }

    private String receiveTicket() throws Exception {
        return mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deviceName":"Laptop","issueDescription":"Does not turn on"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/tickets/[0-9]+")))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.priority").value("NORMAL"))
                .andReturn().getResponse().getHeader("Location");
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class Fixtures {
        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse("2026-02-01T10:00:00Z"), ZoneOffset.UTC);
        }

        @Bean
        TicketService ticketService(Clock clock) {
            return new TicketService(new InMemoryTicketRepository(), new InMemoryTechnicianRepository(), clock,
                    Duration.ofHours(48), Duration.ofHours(8));
        }
    }
}
