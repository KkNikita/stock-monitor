package com.stockmonitor.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stockmonitor.model.PricePoint;
import com.stockmonitor.model.Quote;
import com.stockmonitor.model.Symbols;
import com.stockmonitor.service.MarketDataService;
import com.stockmonitor.service.WatchlistService;

/** Read-only REST endpoints with prices. */
@RestController
@RequestMapping("/api")
public class MarketController {

    private final WatchlistService watchlist;
    private final MarketDataService marketData;

    public MarketController(WatchlistService watchlist, MarketDataService marketData) {
        this.watchlist = watchlist;
        this.marketData = marketData;
    }

    /** GET /api/quotes - current prices of everything on the watchlist. */
    @GetMapping("/quotes")
    public List<Quote> quotes() {
        return marketData.getQuotes(watchlist.list());
    }

    /** GET /api/history/AAPL - daily closing prices for the chart. */
    @GetMapping("/history/{symbol}")
    public List<PricePoint> history(@PathVariable String symbol) {
        return marketData.getHistory(Symbols.normalize(symbol));
    }
}
