package com.stockmonitor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.stockmonitor.client.DemoMarketDataClient;
import com.stockmonitor.client.MarketDataClient;

/** Chooses the data source used by the application. For now this is always the demo data. */
@Configuration
public class MarketDataConfig {

    @Bean
    MarketDataClient marketDataClient() {
        return new DemoMarketDataClient();
    }
}
