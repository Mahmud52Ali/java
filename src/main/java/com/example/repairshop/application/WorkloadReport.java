package com.example.repairshop.application;

import com.example.repairshop.domain.TicketStatus;

import java.util.Map;

public record WorkloadReport(Map<TicketStatus, Long> byStatus, long overdueCount) {
    public WorkloadReport {
        byStatus = Map.copyOf(byStatus);
    }
}
