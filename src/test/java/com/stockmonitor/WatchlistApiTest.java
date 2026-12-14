package com.stockmonitor;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.stockmonitor.watchlist.WatchlistService;

/**
 * Integration test of the whole backend: HTTP request -> controller -> service.
 * Uses the demo data source, so no network is needed.
 */
@SpringBootTest(properties = "stockmonitor.seed-defaults=false")
@AutoConfigureMockMvc
class WatchlistApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private WatchlistService watchlist;

    @BeforeEach
    void emptyWatchlist() {
        watchlist.list().forEach(watchlist::remove);
    }

    private ResultActions add(String symbol) throws Exception {
        return mvc.perform(post("/api/watchlist")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"symbol\":\"" + symbol + "\"}"));
    }

    @Test
    void watchlistStartsEmpty() throws Exception {
        mvc.perform(get("/api/watchlist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/quotes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void addedSymbolIsTrimmedUpperCasedAndShownInQuotes() throws Exception {
        add("  aapl ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("AAPL"));

        mvc.perform(get("/api/quotes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].symbol").value("AAPL"))
                .andExpect(jsonPath("$[0].price").isNumber());
    }

    @Test
    void addingTheSameSymbolTwiceIsRejected() throws Exception {
        add("AAPL").andExpect(status().isCreated());
        add("aapl").andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("AAPL is already on the watchlist"));
    }

    @Test
    void invalidSymbolsAreRejected() throws Exception {
        add("12$").andExpect(status().isBadRequest());
        add("").andExpect(status().isBadRequest());
        add("TOOLONGSYMBOL").andExpect(status().isBadRequest());
    }

    @Test
    void watchlistSizeIsLimited() throws Exception {
        for (String symbol : new String[] {"A", "B", "C", "D", "E", "F"}) {
            add(symbol).andExpect(status().isCreated());
        }
        add("G").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("limited to 6")));
    }

    @Test
    void removingASymbol() throws Exception {
        add("AAPL").andExpect(status().isCreated());

        mvc.perform(delete("/api/watchlist/aapl")).andExpect(status().isNoContent());
        mvc.perform(get("/api/watchlist")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(delete("/api/watchlist/AAPL")).andExpect(status().isNotFound());
    }

    @Test
    void historyReturnsThirtyDailyPrices() throws Exception {
        mvc.perform(get("/api/history/AAPL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(30))
                .andExpect(jsonPath("$[0].date").isString())
                .andExpect(jsonPath("$[0].close").isNumber());
    }

    @Test
    void historyRejectsInvalidSymbol() throws Exception {
        mvc.perform(get("/api/history/12$")).andExpect(status().isBadRequest());
    }
}
