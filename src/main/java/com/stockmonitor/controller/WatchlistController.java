package com.stockmonitor.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stockmonitor.model.WatchlistEntry;
import com.stockmonitor.service.WatchlistService;

/** REST endpoints for adding and removing tickers. The rules live in {@link WatchlistService}. */
@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

    /** JSON body of POST /api/watchlist, e.g. {"symbol": "AAPL"}. */
    public record AddRequest(String symbol) {
    }

    private final WatchlistService watchlist;

    public WatchlistController(WatchlistService watchlist) {
        this.watchlist = watchlist;
    }

    /** GET /api/watchlist - the tickers on the watchlist. */
    @GetMapping
    public List<WatchlistEntry> list() {
        return watchlist.list().stream().map(WatchlistEntry::new).toList();
    }

    /** POST /api/watchlist - adds a ticker. Answers 201 with the added ticker. */
    @PostMapping
    public ResponseEntity<WatchlistEntry> add(@RequestBody AddRequest request) {
        String symbol = watchlist.add(request.symbol());
        return ResponseEntity.status(HttpStatus.CREATED).body(new WatchlistEntry(symbol));
    }

    /** DELETE /api/watchlist/AAPL - removes a ticker. Answers 204. */
    @DeleteMapping("/{symbol}")
    public ResponseEntity<Void> remove(@PathVariable String symbol) {
        watchlist.remove(symbol);
        return ResponseEntity.noContent().build();
    }
}
