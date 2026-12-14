package com.stockmonitor.market;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class DemoMarketDataClientTest {

    private final DemoMarketDataClient client = new DemoMarketDataClient();

    @Test
    void historyHasThirtyWeekdaysInChronologicalOrder() {
        List<PricePoint> history = client.getHistory("AAPL");

        assertThat(history).hasSize(30);
        for (int i = 1; i < history.size(); i++) {
            assertThat(history.get(i).date()).isGreaterThan(history.get(i - 1).date());
        }
        for (PricePoint point : history) {
            DayOfWeek day = LocalDate.parse(point.date()).getDayOfWeek();
            assertThat(day).isNotIn(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
            assertThat(point.close()).isPositive();
        }
    }

    @Test
    void sameSymbolAlwaysGetsTheSameHistory() {
        assertThat(client.getHistory("MSFT")).isEqualTo(client.getHistory("MSFT"));
    }

    @Test
    void differentSymbolsGetDifferentPrices() {
        assertThat(client.getHistory("MSFT")).isNotEqualTo(client.getHistory("TSLA"));
    }

    @Test
    void quoteIsMarkedAsDemoDataAndHasConsistentNumbers() {
        Quote quote = client.getQuote("AAPL");

        assertThat(quote.symbol()).isEqualTo("AAPL");
        assertThat(quote.note()).isEqualTo("Demo data");
        assertThat(quote.price()).isPositive();
        // percent change must have the same sign as the absolute change
        assertThat(Math.signum(quote.changePercent())).isEqualTo(Math.signum(quote.change()));
    }
}
