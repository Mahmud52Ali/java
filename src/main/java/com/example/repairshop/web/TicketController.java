package com.example.repairshop.web;

import com.example.repairshop.application.TicketService;
import com.example.repairshop.application.TicketService.ChangeStatus;
import com.example.repairshop.application.TicketService.ReceiveTicket;
import com.example.repairshop.domain.Priority;
import com.example.repairshop.domain.RepairException;
import com.example.repairshop.domain.TicketStatus;
import com.example.repairshop.web.TicketMapper.TicketResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

import static com.example.repairshop.domain.RepairException.Code.INVALID_REQUEST;

@RestController
@RequestMapping("/tickets")
class TicketController {
    private final TicketService service;
    private final TicketMapper mapper;

    TicketController(TicketService service, TicketMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    ResponseEntity<TicketResponse> receive(@RequestBody CreateTicketRequest request) {
        var command = new ReceiveTicket(request.deviceName(), request.issueDescription(), request.priority());
        TicketResponse ticket = mapper.toResponse(service.receive(command));
        return ResponseEntity.created(URI.create("/tickets/" + ticket.id())).body(ticket);
    }

    @GetMapping("/{id}")
    TicketResponse find(@PathVariable long id) {
        return mapper.toResponse(service.find(id));
    }

    @GetMapping
    List<TicketResponse> findAll(@RequestParam(required = false) String status,
                                 @RequestParam(required = false) String priority) {
        TicketStatus statusFilter = parseFilter(status, TicketStatus.class, "status");
        Priority priorityFilter = parseFilter(priority, Priority.class, "priority");
        return service.findAll(statusFilter, priorityFilter).stream().map(mapper::toResponse).toList();
    }

    @PatchMapping("/{id}/status")
    TicketResponse changeStatus(@PathVariable long id, @RequestBody ChangeStatusRequest request) {
        var command = new ChangeStatus(request.status(), request.technicianId(), request.resolution());
        return mapper.toResponse(service.changeStatus(id, command));
    }

    private static <T extends Enum<T>> T parseFilter(String value, Class<T> type, String field) {
        if (value == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException ex) {
            throw new RepairException(INVALID_REQUEST, "Unknown " + field + ": " + value);
        }
    }

    record CreateTicketRequest(String deviceName, String issueDescription, Priority priority) {
    }

    record ChangeStatusRequest(TicketStatus status, Long technicianId, String resolution) {
    }
}
