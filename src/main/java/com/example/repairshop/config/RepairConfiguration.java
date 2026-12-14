package com.example.repairshop.config;

import com.example.repairshop.application.TechnicianRepository;
import com.example.repairshop.application.TicketRepository;
import com.example.repairshop.application.TicketService;
import com.example.repairshop.application.TicketService.ChangeStatus;
import com.example.repairshop.application.TicketService.ReceiveTicket;
import com.example.repairshop.domain.Priority;
import com.example.repairshop.domain.Ticket;
import com.example.repairshop.domain.TicketStatus;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Configuration
@EnableConfigurationProperties(SlaProperties.class)
public class RepairConfiguration {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    TicketService ticketService(TicketRepository tickets, TechnicianRepository technicians,
                                Clock clock, SlaProperties sla) {
        return new TicketService(tickets, technicians, clock, sla.normal(), sla.urgent());
    }

    @Bean
    ApplicationRunner demoData(TicketService service, TicketRepository tickets, Clock clock, SlaProperties sla) {
        return args -> {
            Instant overdueReceivedAt = clock.instant().minus(sla.urgent()).minus(Duration.ofHours(1));
            tickets.add(id -> Ticket.receive(id, "Lenovo ThinkPad T14",
                    "Ноутбук не включается после подключения зарядки.", Priority.URGENT, overdueReceivedAt, sla.urgent()));

            Ticket phone = service.receive(new ReceiveTicket("Samsung Galaxy A54",
                    "Трещина на экране, сенсор срабатывает через раз.", Priority.NORMAL));
            service.changeStatus(phone.id(), new ChangeStatus(TicketStatus.IN_PROGRESS, 1L, null));

            Ticket tablet = service.receive(new ReceiveTicket("Apple iPad Air",
                    "Планшет заряжается только под углом.", Priority.NORMAL));
            service.changeStatus(tablet.id(), new ChangeStatus(TicketStatus.IN_PROGRESS, 2L, null));
            service.changeStatus(tablet.id(), new ChangeStatus(TicketStatus.READY, null,
                    "Заменили разъём питания, проверили зарядку и передачу данных."));
        };
    }
}
