package com.stockmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Spring Boot starts an embedded web server that will serve both the
 * REST API (/api/...) and the static front-end from src/main/resources/static.
 */
@SpringBootApplication
public class StockMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockMonitorApplication.class, args);
    }
}
