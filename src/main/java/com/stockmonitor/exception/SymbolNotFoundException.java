package com.stockmonitor.exception;

/** The market data source does not know the requested ticker. */
public class SymbolNotFoundException extends MarketDataException {

    public SymbolNotFoundException(String symbol) {
        super("Ticker '" + symbol + "' was not found");
    }
}
