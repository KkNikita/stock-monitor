package com.stockmonitor.market;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class DemoMarketDataClientTest {

    private final DemoMarketDataClient client = new DemoMarketDataClient();

    @Test
    void historyHasThirtyPositivePricesOldestFirst() {
        List<PricePoint> history = client.getHistory("AAPL");

        assertThat(history).hasSize(30);
        assertThat(history).extracting(PricePoint::close).allMatch(price -> price > 0);
        assertThat(history).extracting(PricePoint::date).isSorted();
    }

    @Test
    void quoteIsMarkedAsDemoData() {
        Quote quote = client.getQuote("AAPL");

        assertThat(quote.symbol()).isEqualTo("AAPL");
        assertThat(quote.price()).isPositive();
        assertThat(quote.note()).isEqualTo("Demo data");
    }
}
