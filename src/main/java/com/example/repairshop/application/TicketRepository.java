package com.example.repairshop.application;

import com.example.repairshop.domain.Ticket;

import java.util.List;
import java.util.Optional;
import java.util.function.LongFunction;
import java.util.function.UnaryOperator;

public interface TicketRepository {
    Ticket add(LongFunction<Ticket> createTicket);

    Optional<Ticket> findById(long id);

    List<Ticket> findAll();

    // Apply the change atomically to the current ticket. Leave it intact if the change throws.
    Optional<Ticket> update(long id, UnaryOperator<Ticket> change);
}
