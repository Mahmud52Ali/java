package com.example.repairshop.application;

import com.example.repairshop.application.TicketService.ChangeStatus;
import com.example.repairshop.application.TicketService.ReceiveTicket;
import com.example.repairshop.domain.Priority;
import com.example.repairshop.domain.RepairException;
import com.example.repairshop.domain.Ticket;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongFunction;
import java.util.function.UnaryOperator;

import static com.example.repairshop.domain.Priority.NORMAL;
import static com.example.repairshop.domain.Priority.URGENT;
import static com.example.repairshop.domain.TicketStatus.IN_PROGRESS;
import static com.example.repairshop.domain.TicketStatus.ISSUED;
import static com.example.repairshop.domain.TicketStatus.READY;
import static com.example.repairshop.domain.TicketStatus.RECEIVED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceTest {
    private static final Instant NOW = Instant.parse("2026-02-01T10:00:00Z");
    private final TicketRepository tickets = new FakeTicketRepository();

    @Test
    void receivesNormalByDefaultAndStoresBothDeadlines() {
        TicketService service = serviceAt(NOW);
        Ticket normal = receive(service, null);
        Ticket urgent = receive(service, URGENT);

        assertEquals(NORMAL, normal.priority());
        assertEquals(NOW, normal.receivedAt());
        assertEquals(NOW.plus(Duration.ofHours(48)), normal.deadline());
        assertEquals(NOW.plus(Duration.ofHours(8)), urgent.deadline());
        assertEquals(RECEIVED, normal.status());
    }

    @ParameterizedTest
    @EnumSource(Priority.class)
    void overdueStartsAfterTheDeadlineAndStopsWhenReady(Priority priority) {
        TicketService service = serviceAt(NOW);
        Ticket ticket = receive(service, priority);
        TicketService atDeadline = serviceAt(ticket.deadline());
        TicketService afterDeadline = serviceAt(ticket.deadline().plusNanos(1));

        assertEquals(0, atDeadline.workload().overdueCount());
        assertEquals(1, afterDeadline.workload().overdueCount());
        service.changeStatus(ticket.id(), new ChangeStatus(IN_PROGRESS, 1L, null));
        assertEquals(0, atDeadline.workload().overdueCount());
        assertEquals(1, afterDeadline.workload().overdueCount());
        service.changeStatus(ticket.id(), new ChangeStatus(READY, null, "Replaced the charger"));
        assertEquals(0, afterDeadline.workload().overdueCount());
        service.changeStatus(ticket.id(), new ChangeStatus(ISSUED, null, null));
        assertEquals(0, afterDeadline.workload().overdueCount());
    }

    @Test
    void goesThroughTheWholeCycleAndKeepsTheOriginalData() {
        TicketService service = serviceAt(NOW);
        Ticket received = receive(service, NORMAL);
        long id = received.id();
        Ticket inProgress = service.changeStatus(id, new ChangeStatus(IN_PROGRESS, 1L, null));
        Ticket ready = service.changeStatus(id, new ChangeStatus(READY, null, "Replaced the battery"));
        Ticket issued = service.changeStatus(id, new ChangeStatus(ISSUED, null, null));

        assertEquals(IN_PROGRESS, inProgress.status());
        assertEquals(1L, inProgress.technicianId());
        assertEquals(READY, ready.status());
        assertEquals(ISSUED, issued.status());
        assertEquals(1L, issued.technicianId());
        assertEquals("Replaced the battery", issued.resolution());
        assertEquals(received.deadline(), issued.deadline());
        assertEquals(received.receivedAt(), issued.receivedAt());
        assertEquals(issued, service.find(id));
    }

    @Test
    void rejectsSkippingAStatusAndKeepsTheTicket() {
        TicketService service = serviceAt(NOW);
        Ticket received = receive(service, NORMAL);

        RepairException failure = assertThrows(RepairException.class,
                () -> service.changeStatus(received.id(), new ChangeStatus(ISSUED, null, null)));

        assertEquals(RepairException.Code.INVALID_TRANSITION, failure.code());
        assertEquals(received, service.find(received.id()));
    }

    @Test
    void combinesFiltersAndOrdersByPriorityThenTimeThenId() {
        TicketService service = serviceAt(NOW);
        Ticket normal = receive(serviceAt(NOW.minusSeconds(30)), NORMAL);
        Ticket urgentFirst = receive(service, URGENT);
        Ticket urgentSecond = receive(service, URGENT);
        Ticket urgentOlder = receive(serviceAt(NOW.minusSeconds(10)), URGENT);
        service.changeStatus(urgentOlder.id(), new ChangeStatus(IN_PROGRESS, 1L, null));

        assertEquals(List.of(urgentOlder.id(), urgentFirst.id(), urgentSecond.id(), normal.id()),
                ids(service.findAll(null, null)));
        assertEquals(List.of(urgentFirst.id(), urgentSecond.id()), ids(service.findAll(RECEIVED, URGENT)));
    }

    @Test
    void reportsAllStatusesEvenWhenThereAreNoTickets() {
        WorkloadReport report = serviceAt(NOW).workload();
        assertEquals(Map.of(RECEIVED, 0L, IN_PROGRESS, 0L, READY, 0L, ISSUED, 0L), report.byStatus());
        assertEquals(0, report.overdueCount());
    }

    private TicketService serviceAt(Instant time) {
        return new TicketService(tickets, id -> id == 1L,
                Clock.fixed(time, ZoneOffset.UTC), Duration.ofHours(48), Duration.ofHours(8));
    }

    private static Ticket receive(TicketService service, Priority priority) {
        return service.receive(new ReceiveTicket("Laptop", "Does not charge", priority));
    }

    private static List<Long> ids(List<Ticket> tickets) {
        return tickets.stream().map(Ticket::id).toList();
    }

    private static class FakeTicketRepository implements TicketRepository {
        private final Map<Long, Ticket> storage = new HashMap<>();
        private long nextId;

        @Override
        public Ticket add(LongFunction<Ticket> createTicket) {
            long id = ++nextId;
            Ticket ticket = createTicket.apply(id);
            storage.put(id, ticket);
            return ticket;
        }

        @Override
        public Optional<Ticket> findById(long id) {
            return Optional.ofNullable(storage.get(id));
        }

        @Override
        public List<Ticket> findAll() {
            return List.copyOf(storage.values());
        }

        @Override
        public Optional<Ticket> update(long id, UnaryOperator<Ticket> change) {
            return Optional.ofNullable(storage.computeIfPresent(id, (key, ticket) -> change.apply(ticket)));
        }
    }
}
