package com.stockmonitor.client;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.stockmonitor.model.PricePoint;
import com.stockmonitor.model.Quote;

/**
 * Made-up market data for development, tests and running without an API key.
 *
 * <p>Prices are generated from the ticker name, so a symbol always gets the same history.
 * The latest price moves slightly every minute so the auto-refresh is visible.
 */
public class DemoMarketDataClient implements MarketDataClient {

    static final String NOTE = "Demo data";
    private static final int DAYS = 30;

    @Override
    public Quote getQuote(String symbol) {
        List<PricePoint> history = getHistory(symbol);
        double previousClose = history.get(history.size() - 2).close();
        double lastClose = history.get(history.size() - 1).close();

        // Up to +-0.5% movement that changes once per minute
        long minute = Instant.now().getEpochSecond() / 60;
        double jitter = (new Random(symbol.hashCode() * 31L + minute).nextDouble() - 0.5) * 0.01;

        double price = round(lastClose * (1 + jitter));
        double change = round(price - previousClose);
        double changePercent = round(change / previousClose * 100);
        return new Quote(symbol, symbol + " (demo)", price, change, changePercent, NOTE);
    }

    @Override
    public List<PricePoint> getHistory(String symbol) {
        Random random = new Random(symbol.hashCode());
        double price = 50 + Math.abs(symbol.hashCode() % 300);

        // Collect the last 30 weekdays (newest first), then walk through them oldest first
        List<LocalDate> days = new ArrayList<>();
        LocalDate day = LocalDate.now();
        while (days.size() < DAYS) {
            if (day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY) {
                days.add(day);
            }
            day = day.minusDays(1);
        }
        Collections.reverse(days);

        // Random walk: every day moves the price by up to +-2%
        List<PricePoint> points = new ArrayList<>();
        for (LocalDate d : days) {
            price = Math.max(1, price * (1 + (random.nextDouble() - 0.5) * 0.04));
            points.add(new PricePoint(d.toString(), round(price)));
        }
        return points;
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
