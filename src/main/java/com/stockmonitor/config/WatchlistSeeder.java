package com.stockmonitor.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.stockmonitor.service.WatchlistService;

/** On start-up an empty watchlist gets a few well-known tickers, so the page is not empty. */
@Component
@ConditionalOnProperty(name = "stockmonitor.seed-defaults", havingValue = "true", matchIfMissing = true)
public class WatchlistSeeder implements ApplicationRunner {

    private final WatchlistService watchlist;

    public WatchlistSeeder(WatchlistService watchlist) {
        this.watchlist = watchlist;
    }

    @Override
    public void run(ApplicationArguments args) {
        watchlist.addDefaultsIfEmpty();
    }
}
