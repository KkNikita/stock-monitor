package com.stockmonitor.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.stockmonitor.client.MarketDataClient;
import com.stockmonitor.exception.MarketDataException;
import com.stockmonitor.model.PricePoint;
import com.stockmonitor.model.Quote;

/**
 * Adds a small in-memory cache in front of the market data source.
 *
 * <p>Why: the free API plan allows only a few requests per minute, while the browser
 * refreshes every minute and several people (or tabs) may be open. Quotes are reused for
 * a minute, history for an hour. If the API fails, the last known value is shown instead.
 */
@Service
public class MarketDataService {

    private record Cached<T>(T value, Instant fetchedAt) {
        boolean isFresh(Duration maxAge) {
            return Duration.between(fetchedAt, Instant.now()).compareTo(maxAge) < 0;
        }
    }

    private final MarketDataClient client;
    private final Duration quoteTtl;
    private final Duration historyTtl;
    private final Map<String, Cached<Quote>> quotes = new ConcurrentHashMap<>();
    private final Map<String, Cached<List<PricePoint>>> histories = new ConcurrentHashMap<>();

    public MarketDataService(MarketDataClient client,
                             @Value("${stockmonitor.cache.quote-seconds:60}") long quoteSeconds,
                             @Value("${stockmonitor.cache.history-seconds:3600}") long historySeconds) {
        this.client = client;
        this.quoteTtl = Duration.ofSeconds(quoteSeconds);
        this.historyTtl = Duration.ofSeconds(historySeconds);
    }

    /** Latest price of one symbol; throws if it is unknown and nothing is cached. */
    public Quote getQuote(String symbol) {
        Cached<Quote> cached = quotes.get(symbol);
        if (cached != null && cached.isFresh(quoteTtl)) {
            return cached.value();
        }
        try {
            Quote quote = client.getQuote(symbol);
            quotes.put(symbol, new Cached<>(quote, Instant.now()));
            return quote;
        } catch (MarketDataException e) {
            if (cached != null) {
                return cached.value().withNote("Last known price (" + e.getMessage() + ")");
            }
            throw e;
        }
    }

    /** Quotes for a whole watchlist. A symbol that fails becomes an "unavailable" row instead of failing everything. */
    public List<Quote> getQuotes(List<String> symbols) {
        List<Quote> result = new ArrayList<>();
        for (String symbol : symbols) {
            try {
                result.add(getQuote(symbol));
            } catch (MarketDataException e) {
                result.add(Quote.unavailable(symbol, e.getMessage()));
            }
        }
        return result;
    }

    /** Daily closing prices of one symbol, oldest first. */
    public List<PricePoint> getHistory(String symbol) {
        Cached<List<PricePoint>> cached = histories.get(symbol);
        if (cached != null && cached.isFresh(historyTtl)) {
            return cached.value();
        }
        try {
            List<PricePoint> history = client.getHistory(symbol);
            histories.put(symbol, new Cached<>(history, Instant.now()));
            return history;
        } catch (MarketDataException e) {
            if (cached != null) {
                return cached.value();
            }
            throw e;
        }
    }
}
