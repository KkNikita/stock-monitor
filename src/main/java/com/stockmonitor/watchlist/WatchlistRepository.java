package com.stockmonitor.watchlist;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Database access. Spring Data generates the implementation from the method names. */
public interface WatchlistRepository extends JpaRepository<WatchlistItem, Long> {

    List<WatchlistItem> findAllByOrderByIdAsc();

    Optional<WatchlistItem> findBySymbol(String symbol);

    boolean existsBySymbol(String symbol);
}
