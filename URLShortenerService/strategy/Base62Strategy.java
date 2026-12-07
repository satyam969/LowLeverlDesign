package strategy;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Base62Strategy — generates short URLs by encoding a monotonically
 * increasing counter into Base62 ([a-z A-Z 0-9], 62 characters).
 *
 * Advantages over hash-based approach:
 *  - Zero collision risk — counter always produces a unique number
 *  - No need for UrlManager dependency (clean separation of concerns)
 *  - 7 characters → 62^7 ≈ 3.5 trillion unique URLs
 *
 * Trade-off: Same long URL shortened twice gives different short codes
 * (not idempotent). In production, a distributed counter (Redis INCR)
 * would replace the AtomicLong.
 */
public class Base62Strategy implements ShortenerStrategy {

    private static final String CHARS =
        "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    // Start at 1_000_000 so encoded output is always ≥ 4 chars
    private final AtomicLong counter = new AtomicLong(1_000_000L);

    @Override
    public String generateShortUrl(String longUrl) {
        long id = counter.getAndIncrement();
        return encode(id);
    }

    private String encode(long id) {
        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            sb.append(CHARS.charAt((int) (id % 62)));
            id /= 62;
        }
        return sb.reverse().toString();
    }
}
