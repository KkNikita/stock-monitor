package com.stockmonitor.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.stockmonitor.client.MarketDataClient;
import com.stockmonitor.exception.MarketDataException;
import com.stockmonitor.exception.SymbolNotFoundException;
import com.stockmonitor.model.PricePoint;
import com.stockmonitor.model.Quote;

class MarketDataServiceTest {

    private static final Quote APPLE = new Quote("AAPL", "Apple Inc", 200.0, 1.5, 0.75, null);

    private MarketDataClient client;

    @BeforeEach
    void setUp() {
        client = mock(MarketDataClient.class);
    }

    @Test
    void given_freshCachedQuote_when_getQuoteTwice_then_apiIsCalledOnce() {
        when(client.getQuote("AAPL")).thenReturn(APPLE);
        MarketDataService service = new MarketDataService(client, 60, 3600);

        service.getQuote("AAPL");
        service.getQuote("AAPL");

        verify(client, times(1)).getQuote("AAPL");
    }

    @Test
    void given_expiredCachedQuote_when_getQuote_then_apiIsCalledAgain() {
        when(client.getQuote("AAPL")).thenReturn(APPLE);
        MarketDataService service = new MarketDataService(client, 0, 0); // ttl 0 = always expired

        service.getQuote("AAPL");
        service.getQuote("AAPL");

        verify(client, times(2)).getQuote("AAPL");
    }

    @Test
    void given_cachedQuoteAndFailingApi_when_getQuote_then_lastKnownPriceWithNote() {
        when(client.getQuote("AAPL"))
                .thenReturn(APPLE)
                .thenThrow(new MarketDataException("rate limit reached"));
        MarketDataService service = new MarketDataService(client, 0, 0);

        service.getQuote("AAPL");
        Quote second = service.getQuote("AAPL");

        assertThat(second.price()).isEqualTo(200.0);
        assertThat(second.note()).contains("Last known price").contains("rate limit reached");
    }

    @Test
    void given_failingApiAndEmptyCache_when_getQuote_then_throws() {
        when(client.getQuote("AAPL")).thenThrow(new MarketDataException("api down"));
        MarketDataService service = new MarketDataService(client, 60, 3600);

        assertThatThrownBy(() -> service.getQuote("AAPL"))
                .isInstanceOf(MarketDataException.class)
                .hasMessage("api down");
    }

    @Test
    void given_oneFailingSymbol_when_getQuotes_then_otherSymbolsStillReturned() {
        when(client.getQuote("AAPL")).thenReturn(APPLE);
        when(client.getQuote("BAD")).thenThrow(new SymbolNotFoundException("BAD"));
        MarketDataService service = new MarketDataService(client, 60, 3600);

        List<Quote> quotes = service.getQuotes(List.of("AAPL", "BAD"));

        assertThat(quotes).hasSize(2);
        assertThat(quotes.get(0).price()).isEqualTo(200.0);
        assertThat(quotes.get(1).price()).isNull();
        assertThat(quotes.get(1).note()).contains("BAD");
    }

    @Test
    void given_cachedHistory_when_getHistoryTwice_then_apiIsCalledOnce() {
        when(client.getHistory(anyString())).thenReturn(List.of(new PricePoint("2026-01-02", 100.0)));
        MarketDataService service = new MarketDataService(client, 60, 3600);

        service.getHistory("AAPL");
        service.getHistory("AAPL");

        verify(client, times(1)).getHistory("AAPL");
    }
}
