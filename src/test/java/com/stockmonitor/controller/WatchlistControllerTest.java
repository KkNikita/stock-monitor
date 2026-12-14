package com.stockmonitor.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.stockmonitor.service.WatchlistService;

@WebMvcTest(WatchlistController.class)
class WatchlistControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private WatchlistService watchlist;

    @Test
    void given_twoSymbols_when_getWatchlist_then_returnsBoth() throws Exception {
        when(watchlist.list()).thenReturn(List.of("AAPL", "MSFT"));

        mvc.perform(get("/api/watchlist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].symbol").value("AAPL"));
    }

    @Test
    void given_validSymbol_when_postWatchlist_then_created() throws Exception {
        when(watchlist.add("aapl")).thenReturn("AAPL");

        mvc.perform(post("/api/watchlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\":\"aapl\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("AAPL"));
    }

    @Test
    void given_duplicateSymbol_when_postWatchlist_then_conflictWithMessage() throws Exception {
        when(watchlist.add("AAPL"))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "AAPL is already on the watchlist"));

        mvc.perform(post("/api/watchlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\":\"AAPL\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("AAPL is already on the watchlist"));
    }

    @Test
    void given_symbolOnWatchlist_when_deleteSymbol_then_noContent() throws Exception {
        mvc.perform(delete("/api/watchlist/AAPL"))
                .andExpect(status().isNoContent());
    }

    @Test
    void given_symbolNotOnWatchlist_when_deleteSymbol_then_notFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "AAPL is not on the watchlist"))
                .when(watchlist).remove("AAPL");

        mvc.perform(delete("/api/watchlist/AAPL"))
                .andExpect(status().isNotFound());
    }
}
