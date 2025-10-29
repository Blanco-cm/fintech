// config/DataInitializer.java
package com.roboadvisor.config;

import com.roboadvisor.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final MarketDataService marketDataService;

    @Override
    public void run(String... args) {
        try {
            log.info("Starting application data initialization...");
            marketDataService.initializeSampleData();
            log.info("Application data initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize application data", e);
            // Don't rethrow to allow application to start
        }
    }
}