package com.stockmonitor;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.stockmonitor.model.PricePoint;
import com.stockmonitor.model.Quote;
import com.stockmonitor.model.WatchlistEntry;
import com.stockmonitor.model.WatchlistItem;
import com.stockmonitor.repository.WatchlistRepository;

/**
 * Integration test of the whole backend: real HTTP requests, the real application and a real
 * PostgreSQL started in a Docker container. Prices come from the demo data source.
 * Needs a running Docker daemon.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "stockmonitor.seed-defaults=false")
@Testcontainers
class WatchlistApiIntegrationTest {

    // @ServiceConnection points the application's datasource at this container
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private WatchlistRepository repository;

    @BeforeEach
    void emptyWatchlist() {
        repository.deleteAll();
    }

    @Test
    void given_validSymbol_when_postWatchlist_then_createdAndStoredInDatabase() {
        ResponseEntity<WatchlistEntry> response =
                http.postForEntity("/api/watchlist", Map.of("symbol", " nvda "), WatchlistEntry.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().symbol()).isEqualTo("NVDA");
        assertThat(repository.existsBySymbol("NVDA")).isTrue();
    }

    @Test
    void given_symbolAlreadyStored_when_postAgain_then_conflict() {
        repository.save(new WatchlistItem("AAPL"));

        ResponseEntity<Map> response = http.postForEntity("/api/watchlist", Map.of("symbol", "aapl"), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().get("message")).isEqualTo("AAPL is already on the watchlist");
    }

    @Test
    void given_invalidSymbol_when_postWatchlist_then_badRequest() {
        ResponseEntity<Map> response = http.postForEntity("/api/watchlist", Map.of("symbol", "12$"), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(repository.count()).isZero();
    }

    @Test
    void given_storedSymbols_when_getQuotes_then_returnsAQuotePerSymbol() {
        repository.save(new WatchlistItem("AAPL"));
        repository.save(new WatchlistItem("MSFT"));

        ResponseEntity<Quote[]> response = http.getForEntity("/api/quotes", Quote[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).extracting(Quote::symbol).containsExactly("AAPL", "MSFT");
        assertThat(response.getBody()).extracting(Quote::price).doesNotContainNull();
    }

    @Test
    void given_symbol_when_getHistory_then_returnsThirtyPricePoints() {
        ResponseEntity<PricePoint[]> response = http.getForEntity("/api/history/aapl", PricePoint[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(30);
    }

    @Test
    void given_storedSymbol_when_delete_then_noContentAndRemovedFromDatabase() {
        repository.save(new WatchlistItem("AAPL"));

        ResponseEntity<Void> response =
                http.exchange("/api/watchlist/AAPL", HttpMethod.DELETE, null, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(repository.existsBySymbol("AAPL")).isFalse();
    }

    @Test
    void given_symbolNotStored_when_delete_then_notFound() {
        ResponseEntity<Void> response =
                http.exchange("/api/watchlist/AAPL", HttpMethod.DELETE, null, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
