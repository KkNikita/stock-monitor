package com.stockmonitor.model;

/** One ticker on the watchlist, as returned by the REST API. */
public record WatchlistEntry(String symbol) {
}
