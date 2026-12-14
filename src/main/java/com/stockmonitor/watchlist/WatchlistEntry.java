package com.stockmonitor.watchlist;

/** One ticker on the watchlist, as returned by the REST API. */
public record WatchlistEntry(String symbol) {
}
