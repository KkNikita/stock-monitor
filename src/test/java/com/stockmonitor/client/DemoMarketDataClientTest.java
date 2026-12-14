package com.stockmonitor.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.stockmonitor.model.PricePoint;
import com.stockmonitor.model.Quote;

class DemoMarketDataClientTest {

    private final DemoMarketDataClient client = new DemoMarketDataClient();

    @Test
    void given_symbol_when_getHistory_then_thirtyPositivePricesOldestFirst() {
        List<PricePoint> history = client.getHistory("AAPL");

        assertThat(history).hasSize(30);
        assertThat(history).extracting(PricePoint::close).allMatch(price -> price > 0);
        assertThat(history).extracting(PricePoint::date).isSorted();
    }

    @Test
    void given_symbol_when_getQuote_then_markedAsDemoData() {
        Quote quote = client.getQuote("AAPL");

        assertThat(quote.symbol()).isEqualTo("AAPL");
        assertThat(quote.price()).isPositive();
        assertThat(quote.note()).isEqualTo("Demo data");
    }
}
