package com.stockmonitor.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.stockmonitor.model.Symbols;
import com.stockmonitor.model.WatchlistItem;
import com.stockmonitor.repository.WatchlistRepository;

/**
 * The rules of the watchlist: which tickers are valid, no duplicates, a maximum size.
 * The tickers themselves are stored in the database.
 * Rule violations are reported with {@link ResponseStatusException}, which becomes an HTTP error.
 */
@Service
public class WatchlistService {

    private static final List<String> DEFAULTS = List.of("AAPL", "MSFT", "TSLA");

    private final WatchlistRepository repository;
    private final MarketDataService marketData;
    private final int maxSymbols;

    public WatchlistService(WatchlistRepository repository,
                            MarketDataService marketData,
                            @Value("${stockmonitor.max-symbols:6}") int maxSymbols) {
        this.repository = repository;
        this.marketData = marketData;
        this.maxSymbols = maxSymbols;
    }

    /** The tickers in the order they were added. */
    public List<String> list() {
        return repository.findAllByOrderByIdAsc().stream()
                .map(WatchlistItem::getSymbol)
                .toList();
    }

    /**
     * Adds a ticker and returns its normalised form (upper case).
     * Answers 400 (invalid or list full), 404 (unknown ticker) or 409 (already added).
     */
    public String add(String rawSymbol) {
        String symbol = Symbols.normalize(rawSymbol);

        if (repository.existsBySymbol(symbol)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, symbol + " is already on the watchlist");
        }
        if (repository.count() >= maxSymbols) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The watchlist is limited to " + maxSymbols + " tickers (free API plan limit)");
        }

        // Look the price up first: this rejects unknown tickers (404) and fills the cache for the next refresh
        marketData.getQuote(symbol);

        repository.save(new WatchlistItem(symbol));
        return symbol;
    }

    /** Removes a ticker. Answers 404 if it is not on the watchlist. */
    public void remove(String rawSymbol) {
        String symbol = Symbols.normalize(rawSymbol);
        WatchlistItem item = repository.findBySymbol(symbol)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        symbol + " is not on the watchlist"));
        repository.delete(item);
    }

    /** Fills an empty watchlist with a few well-known tickers (used on start-up). */
    public void addDefaultsIfEmpty() {
        if (repository.count() == 0) {
            DEFAULTS.forEach(symbol -> repository.save(new WatchlistItem(symbol)));
        }
    }
}
