package com.example.repairshop.memory;

import com.example.repairshop.application.TechnicianRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public class InMemoryTechnicianRepository implements TechnicianRepository {
    private static final Set<Long> DEMO_TECHNICIAN_IDS = Set.of(1L, 2L);

    @Override
    public boolean existsById(long id) {
        return DEMO_TECHNICIAN_IDS.contains(id);
    }
}
