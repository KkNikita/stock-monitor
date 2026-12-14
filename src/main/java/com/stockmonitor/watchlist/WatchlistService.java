package com.stockmonitor.watchlist;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.stockmonitor.market.MarketDataService;
import com.stockmonitor.market.Symbols;

/**
 * The rules of the watchlist: which tickers are valid, no duplicates, a maximum size.
 *
 * <p>For now the list is kept in memory (it is empty again after a restart).
 * A later step stores it in a database; only this class has to change for that.
 * Rule violations are reported with {@link ResponseStatusException}, which becomes an HTTP error.
 */
@Service
public class WatchlistService {

    private static final List<String> DEFAULTS = List.of("AAPL", "MSFT", "TSLA");

    private final MarketDataService marketData;
    private final int maxSymbols;
    private final List<String> symbols = new CopyOnWriteArrayList<>();

    public WatchlistService(MarketDataService marketData,
                            @Value("${stockmonitor.max-symbols:6}") int maxSymbols) {
        this.marketData = marketData;
        this.maxSymbols = maxSymbols;
    }

    /** The tickers in the order they were added. */
    public List<String> list() {
        return List.copyOf(symbols);
    }

    /**
     * Adds a ticker and returns its normalised form (upper case).
     * Answers 400 (invalid or list full), 404 (unknown ticker) or 409 (already added).
     */
    public synchronized String add(String rawSymbol) {
        String symbol = Symbols.normalize(rawSymbol);

        if (symbols.contains(symbol)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, symbol + " is already on the watchlist");
        }
        if (symbols.size() >= maxSymbols) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The watchlist is limited to " + maxSymbols + " tickers (free API plan limit)");
        }

        // Look the price up first: this rejects unknown tickers (404) and fills the cache for the next refresh
        marketData.getQuote(symbol);

        symbols.add(symbol);
        return symbol;
    }

    /** Removes a ticker. Answers 404 if it is not on the watchlist. */
    public synchronized void remove(String rawSymbol) {
        String symbol = Symbols.normalize(rawSymbol);
        if (!symbols.remove(symbol)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, symbol + " is not on the watchlist");
        }
    }

    /** Fills an empty watchlist with a few well-known tickers (used on start-up). */
    public synchronized void addDefaultsIfEmpty() {
        if (symbols.isEmpty()) {
            symbols.addAll(DEFAULTS);
        }
    }
}
