package com.example.repairshop.application;

import com.example.repairshop.domain.Priority;
import com.example.repairshop.domain.RepairException;
import com.example.repairshop.domain.Ticket;
import com.example.repairshop.domain.TicketStatus;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;

import static com.example.repairshop.domain.RepairException.Code.INVALID_REQUEST;
import static com.example.repairshop.domain.RepairException.Code.TECHNICIAN_NOT_FOUND;
import static com.example.repairshop.domain.RepairException.Code.TICKET_NOT_FOUND;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

public class TicketService {
    private static final Comparator<Ticket> QUEUE_ORDER = Comparator.comparing(Ticket::priority)
            .thenComparing(Ticket::receivedAt)
            .thenComparingLong(Ticket::id);

    private final TicketRepository tickets;
    private final TechnicianRepository technicians;
    private final Clock clock;
    private final Duration normalSla;
    private final Duration urgentSla;

    public TicketService(TicketRepository tickets, TechnicianRepository technicians, Clock clock,
                         Duration normalSla, Duration urgentSla) {
        this.tickets = tickets;
        this.technicians = technicians;
        this.clock = clock;
        this.normalSla = normalSla;
        this.urgentSla = urgentSla;
    }

    public Ticket receive(ReceiveTicket request) {
        Instant receivedAt = clock.instant();
        Duration sla = request.priority() == Priority.URGENT ? urgentSla : normalSla;
        return tickets.add(id -> Ticket.receive(id, request.deviceName(), request.issueDescription(),
                request.priority(), receivedAt, sla));
    }

    public Ticket find(long id) {
        return tickets.findById(id).orElseThrow(() -> ticketNotFound(id));
    }

    public List<Ticket> findAll(TicketStatus status, Priority priority) {
        return tickets.findAll().stream()
                .filter(ticket -> status == null || ticket.status() == status)
                .filter(ticket -> priority == null || ticket.priority() == priority)
                .sorted(QUEUE_ORDER)
                .toList();
    }

    public Ticket changeStatus(long id, ChangeStatus request) {
        return tickets.update(id, current -> {
            Ticket updated = current.changeStatus(request.status(), request.technicianId(), request.resolution());
            if (request.status() == TicketStatus.IN_PROGRESS && !technicians.existsById(request.technicianId())) {
                throw new RepairException(TECHNICIAN_NOT_FOUND, "Technician " + request.technicianId() + " was not found");
            }
            return updated;
        }).orElseThrow(() -> ticketNotFound(id));
    }

    public WorkloadReport workload() {
        List<Ticket> snapshot = tickets.findAll();
        Instant now = clock.instant();
        var counts = snapshot.stream().collect(groupingBy(Ticket::status,
                () -> new EnumMap<>(TicketStatus.class), counting()));
        for (TicketStatus status : TicketStatus.values()) {
            counts.putIfAbsent(status, 0L);
        }
        long overdue = snapshot.stream().filter(ticket -> ticket.isOverdue(now)).count();
        return new WorkloadReport(counts, overdue);
    }

    private static RepairException ticketNotFound(long id) {
        return new RepairException(TICKET_NOT_FOUND, "Ticket " + id + " was not found");
    }

    private static String requiredText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new RepairException(INVALID_REQUEST, field + " must not be blank");
        }
        return value.strip();
    }

    public record ReceiveTicket(String deviceName, String issueDescription, Priority priority) {
        public ReceiveTicket {
            deviceName = requiredText(deviceName, "deviceName");
            issueDescription = requiredText(issueDescription, "issueDescription");
            priority = priority == null ? Priority.NORMAL : priority;
        }
    }

    public record ChangeStatus(TicketStatus status, Long technicianId, String resolution) {
        public ChangeStatus {
            if (status == null) {
                throw new RepairException(INVALID_REQUEST, "status is required");
            }
            if (status == TicketStatus.IN_PROGRESS && technicianId == null) {
                throw new RepairException(INVALID_REQUEST, "technicianId is required for IN_PROGRESS");
            }
            if (status == TicketStatus.READY) {
                resolution = requiredText(resolution, "resolution");
            }
        }
    }
}
