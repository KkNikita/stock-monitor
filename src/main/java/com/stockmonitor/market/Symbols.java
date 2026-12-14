package com.stockmonitor.market;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Validation of ticker symbols coming from the browser. */
public final class Symbols {

    // Letters, digits, dot and dash; must start with a letter (e.g. AAPL, BRK.B)
    private static final Pattern VALID = Pattern.compile("[A-Z][A-Z0-9.\\-]{0,9}");

    private Symbols() {
    }

    /**
     * Trims and upper-cases a symbol.
     *
     * @throws ResponseStatusException with status 400 if it is not a valid ticker
     */
    public static String normalize(String raw) {
        String symbol = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
        if (!VALID.matcher(symbol).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid ticker symbol. Use letters and digits only, for example AAPL.");
        }
        return symbol;
    }
}
