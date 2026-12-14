package com.stockmonitor.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.stockmonitor.exception.MarketDataException;
import com.stockmonitor.exception.SymbolNotFoundException;
import com.stockmonitor.model.PricePoint;
import com.stockmonitor.model.Quote;
import com.stockmonitor.service.MarketDataService;
import com.stockmonitor.service.WatchlistService;

@WebMvcTest(MarketController.class)
class MarketControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private WatchlistService watchlist;

    @MockitoBean
    private MarketDataService marketData;

    @Test
    void given_symbolOnWatchlist_when_getQuotes_then_returnsItsQuote() throws Exception {
        when(watchlist.list()).thenReturn(List.of("AAPL"));
        when(marketData.getQuotes(List.of("AAPL")))
                .thenReturn(List.of(new Quote("AAPL", "Apple Inc", 200.0, 1.5, 0.75, null)));

        mvc.perform(get("/api/quotes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("AAPL"))
                .andExpect(jsonPath("$[0].price").value(200.0))
                .andExpect(jsonPath("$[0].changePercent").value(0.75));
    }

    @Test
    void given_lowerCaseSymbol_when_getHistory_then_returnsPricePoints() throws Exception {
        when(marketData.getHistory("AAPL")).thenReturn(
                List.of(new PricePoint("2026-12-10", 270.0), new PricePoint("2026-12-11", 272.1)));

        mvc.perform(get("/api/history/aapl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].close").value(272.1));
    }

    @Test
    void given_invalidSymbol_when_getHistory_then_badRequest() throws Exception {
        mvc.perform(get("/api/history/12$"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void given_unknownSymbol_when_getHistory_then_notFound() throws Exception {
        when(marketData.getHistory("NOPE")).thenThrow(new SymbolNotFoundException("NOPE"));

        mvc.perform(get("/api/history/NOPE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Ticker 'NOPE' was not found"));
    }

    @Test
    void given_failingDataSource_when_getHistory_then_badGateway() throws Exception {
        when(marketData.getHistory("AAPL")).thenThrow(new MarketDataException("rate limit reached"));

        mvc.perform(get("/api/history/AAPL"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("rate limit reached"));
    }
}
