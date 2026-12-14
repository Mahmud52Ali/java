package com.example.repairshop.config;

import com.example.repairshop.RepairShopApplication;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvalidSlaTest {
    @ParameterizedTest
    @CsvSource({
            "0h, must be positive durations",
            "48h, must be shorter than repair.sla.normal"
    })
    void invalidValuePreventsStartup(String duration, String message) {
        assertThatThrownBy(() -> {
            try (var context = new SpringApplicationBuilder(RepairShopApplication.class)
                    .web(WebApplicationType.NONE).logStartupInfo(false)
                    .run("--repair.sla.urgent=" + duration, "--spring.main.banner-mode=off")) {
                // Close the context if startup unexpectedly succeeds.
            }
        })
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasStackTraceContaining(message);
    }
}
