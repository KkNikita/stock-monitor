package com.stockmonitor.client;

import java.util.List;

import com.stockmonitor.exception.MarketDataException;
import com.stockmonitor.exception.SymbolNotFoundException;
import com.stockmonitor.model.PricePoint;
import com.stockmonitor.model.Quote;

/**
 * Source of market data. The rest of the application only knows this interface, so the
 * data source can be replaced without touching the services and controllers.
 * Currently there is one implementation: {@link DemoMarketDataClient}.
 */
public interface MarketDataClient {

    /**
     * Latest price of one stock.
     *
     * @throws SymbolNotFoundException if the ticker does not exist
     * @throws MarketDataException     if the data source cannot be used right now
     */
    Quote getQuote(String symbol);

    /** Daily closing prices of the last ~30 trading days, oldest first. */
    List<PricePoint> getHistory(String symbol);
}
