package com.example.repairshop.memory;

import com.example.repairshop.application.TicketRepository;
import com.example.repairshop.domain.Ticket;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongFunction;
import java.util.function.UnaryOperator;

@Repository
public class InMemoryTicketRepository implements TicketRepository {
    private final ConcurrentHashMap<Long, Ticket> tickets = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public Ticket add(LongFunction<Ticket> createTicket) {
        long id = ids.incrementAndGet();
        Ticket ticket = createTicket.apply(id);
        tickets.put(id, ticket);
        return ticket;
    }

    @Override
    public Optional<Ticket> findById(long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public List<Ticket> findAll() {
        return List.copyOf(tickets.values());
    }

    @Override
    public Optional<Ticket> update(long id, UnaryOperator<Ticket> change) {
        return Optional.ofNullable(tickets.computeIfPresent(id, (key, current) -> change.apply(current)));
    }
}
