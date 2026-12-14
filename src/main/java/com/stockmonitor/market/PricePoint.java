package com.stockmonitor.market;

/** The closing price of a stock on one day. {@code date} is formatted as yyyy-MM-dd. */
public record PricePoint(String date, double close) {
}
