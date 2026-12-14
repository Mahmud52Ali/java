package com.example.repairshop.domain;

import java.time.Duration;
import java.time.Instant;

import static com.example.repairshop.domain.RepairException.Code.INVALID_TRANSITION;

public record Ticket(
        long id,
        String deviceName,
        String issueDescription,
        Priority priority,
        TicketStatus status,
        Instant receivedAt,
        Instant deadline,
        Long technicianId,
        String resolution
) {
    public static Ticket receive(long id, String deviceName, String issueDescription,
                                 Priority priority, Instant receivedAt, Duration sla) {
        return new Ticket(id, deviceName, issueDescription, priority, TicketStatus.RECEIVED,
                receivedAt, receivedAt.plus(sla), null, null);
    }

    public Ticket changeStatus(TicketStatus next, Long assignedTechnician, String completedWork) {
        boolean allowed = switch (status) {
            case RECEIVED -> next == TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> next == TicketStatus.READY;
            case READY -> next == TicketStatus.ISSUED;
            case ISSUED -> false;
        };
        if (!allowed) {
            throw new RepairException(INVALID_TRANSITION, "Cannot change status from " + status + " to " + next);
        }

        return new Ticket(id, deviceName, issueDescription, priority, next, receivedAt, deadline,
                next == TicketStatus.IN_PROGRESS ? assignedTechnician : technicianId,
                next == TicketStatus.READY ? completedWork : resolution);
    }

    public boolean isOverdue(Instant now) {
        return (status == TicketStatus.RECEIVED || status == TicketStatus.IN_PROGRESS) && now.isAfter(deadline);
    }
}
