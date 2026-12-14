package com.stockmonitor.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.stockmonitor.exception.SymbolNotFoundException;
import com.stockmonitor.model.WatchlistItem;
import com.stockmonitor.repository.WatchlistRepository;

class WatchlistServiceTest {

    private WatchlistRepository repository;
    private MarketDataService marketData;
    private WatchlistService watchlist;

    @BeforeEach
    void setUp() {
        repository = mock(WatchlistRepository.class);
        marketData = mock(MarketDataService.class);
        watchlist = new WatchlistService(repository, marketData, 2); // list limited to 2 tickers
    }

    @Test
    void given_twoStoredItems_when_list_then_returnsSymbolsInOrder() {
        when(repository.findAllByOrderByIdAsc())
                .thenReturn(List.of(new WatchlistItem("AAPL"), new WatchlistItem("MSFT")));

        assertThat(watchlist.list()).containsExactly("AAPL", "MSFT");
    }

    @Test
    void given_symbolWithSpacesAndLowerCase_when_add_then_storesItTrimmedAndUpperCased() {
        String added = watchlist.add("  aapl ");

        ArgumentCaptor<WatchlistItem> saved = ArgumentCaptor.forClass(WatchlistItem.class);
        verify(repository).save(saved.capture());
        assertThat(added).isEqualTo("AAPL");
        assertThat(saved.getValue().getSymbol()).isEqualTo("AAPL");
    }

    @Test
    void given_symbolAlreadyOnWatchlist_when_addAgain_then_conflict() {
        when(repository.existsBySymbol("AAPL")).thenReturn(true);

        assertStatus(HttpStatus.CONFLICT, () -> watchlist.add("aapl"));
    }

    @Test
    void given_invalidSymbol_when_add_then_badRequest() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> watchlist.add("12$"));
    }

    @Test
    void given_fullWatchlist_when_add_then_badRequest() {
        when(repository.count()).thenReturn(2L);

        assertStatus(HttpStatus.BAD_REQUEST, () -> watchlist.add("TSLA"));
    }

    @Test
    void given_unknownTicker_when_add_then_throwsAndNothingIsStored() {
        when(marketData.getQuote("NOPE")).thenThrow(new SymbolNotFoundException("NOPE"));

        assertThatThrownBy(() -> watchlist.add("NOPE")).isInstanceOf(SymbolNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void given_symbolOnWatchlist_when_remove_then_itIsDeleted() {
        WatchlistItem item = new WatchlistItem("AAPL");
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.of(item));

        watchlist.remove("aapl");

        verify(repository).delete(item);
    }

    @Test
    void given_symbolNotOnWatchlist_when_remove_then_notFound() {
        when(repository.findBySymbol("AAPL")).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () -> watchlist.remove("AAPL"));
    }

    @Test
    void given_emptyWatchlist_when_addDefaults_then_savesThreeTickers() {
        when(repository.count()).thenReturn(0L);

        watchlist.addDefaultsIfEmpty();

        verify(repository, times(3)).save(any(WatchlistItem.class));
    }

    @Test
    void given_nonEmptyWatchlist_when_addDefaults_then_nothingIsSaved() {
        when(repository.count()).thenReturn(1L);

        watchlist.addDefaultsIfEmpty();

        verify(repository, never()).save(any());
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
