package com.example.repairshop.web;

import com.example.repairshop.domain.Priority;
import com.example.repairshop.domain.Ticket;
import com.example.repairshop.domain.TicketStatus;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
class TicketMapper {
    private final Clock clock;

    TicketMapper(Clock clock) {
        this.clock = clock;
    }

    TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(ticket.id(), ticket.deviceName(), ticket.issueDescription(),
                ticket.priority(), ticket.status(), ticket.receivedAt(), ticket.deadline(),
                ticket.technicianId(), ticket.resolution(), ticket.isOverdue(clock.instant()));
    }

    record TicketResponse(long id, String deviceName, String issueDescription, Priority priority,
                          TicketStatus status, Instant receivedAt, Instant deadline,
                          Long technicianId, String resolution, boolean overdue) {
    }
}
