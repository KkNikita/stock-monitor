package com.stockmonitor.exception;

/** The market data source failed (network problem, rate limit, bad API key, ...). */
public class MarketDataException extends RuntimeException {

    public MarketDataException(String message) {
        super(message);
    }

    public MarketDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
