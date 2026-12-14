package com.stockmonitor.watchlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.stockmonitor.market.MarketDataService;
import com.stockmonitor.market.SymbolNotFoundException;

class WatchlistServiceTest {

    private MarketDataService marketData;
    private WatchlistService watchlist;

    @BeforeEach
    void setUp() {
        marketData = mock(MarketDataService.class);
        watchlist = new WatchlistService(marketData, 2); // list limited to 2 tickers
    }

    @Test
    void given_symbolWithSpacesAndLowerCase_when_add_then_storesItTrimmedAndUpperCased() {
        String added = watchlist.add("  aapl ");

        assertThat(added).isEqualTo("AAPL");
        assertThat(watchlist.list()).containsExactly("AAPL");
    }

    @Test
    void given_symbolAlreadyOnWatchlist_when_addAgain_then_conflict() {
        watchlist.add("AAPL");

        assertStatus(HttpStatus.CONFLICT, () -> watchlist.add("aapl"));
    }

    @Test
    void given_invalidSymbol_when_add_then_badRequest() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> watchlist.add("12$"));
    }

    @Test
    void given_fullWatchlist_when_add_then_badRequest() {
        watchlist.add("AAPL");
        watchlist.add("MSFT");

        assertStatus(HttpStatus.BAD_REQUEST, () -> watchlist.add("TSLA"));
    }

    @Test
    void given_unknownTicker_when_add_then_throwsAndNothingIsStored() {
        when(marketData.getQuote("NOPE")).thenThrow(new SymbolNotFoundException("NOPE"));

        assertThatThrownBy(() -> watchlist.add("NOPE")).isInstanceOf(SymbolNotFoundException.class);
        assertThat(watchlist.list()).isEmpty();
    }

    @Test
    void given_symbolOnWatchlist_when_remove_then_itIsGone() {
        watchlist.add("AAPL");

        watchlist.remove("aapl");

        assertThat(watchlist.list()).isEmpty();
    }

    @Test
    void given_symbolNotOnWatchlist_when_remove_then_notFound() {
        assertStatus(HttpStatus.NOT_FOUND, () -> watchlist.remove("AAPL"));
    }

    @Test
    void given_emptyWatchlist_when_defaultsAddedTwice_then_theyAppearOnce() {
        watchlist.addDefaultsIfEmpty();
        assertThat(watchlist.list()).containsExactly("AAPL", "MSFT", "TSLA");

        watchlist.addDefaultsIfEmpty();
        assertThat(watchlist.list()).hasSize(3);
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
