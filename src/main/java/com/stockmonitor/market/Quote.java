package com.stockmonitor.market;

/**
 * Current price information for one stock.
 *
 * <p>The numbers are null when no price could be fetched. {@code note} then (or when a
 * cached price is shown) explains the situation to the user.
 */
public record Quote(
        String symbol,
        String name,
        Double price,
        Double change,
        Double changePercent,
        String note) {

    /** A row for a symbol whose price could not be fetched at all. */
    public static Quote unavailable(String symbol, String note) {
        return new Quote(symbol, symbol, null, null, null, note);
    }

    /** Same quote with a different note, e.g. "Last known price". */
    public Quote withNote(String newNote) {
        return new Quote(symbol, name, price, change, changePercent, newNote);
    }
}
