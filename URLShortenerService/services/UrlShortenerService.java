package services;

import entities.ShortUrl;
import managers.UrlManager;
import strategy.ShortenerStrategy;

public class UrlShortenerService {
    private final UrlManager urlManager;
    private final ShortenerStrategy shortenerStrategy;

    public UrlShortenerService(UrlManager urlManager, ShortenerStrategy shortenerStrategy) {
        this.urlManager = urlManager;
        this.shortenerStrategy = shortenerStrategy;
    }

    /** Shorten a URL that never expires. */
    public String shortenUrl(String longUrl) {
        String sUrl = shortenerStrategy.generateShortUrl(longUrl);
        urlManager.addUrl(sUrl, new ShortUrl(sUrl, longUrl));
        return sUrl;
    }

    /** Shorten a URL with a time-to-live in milliseconds. */
    public String shortenUrl(String longUrl, long ttlMillis) {
        String sUrl = shortenerStrategy.generateShortUrl(longUrl);
        urlManager.addUrl(sUrl, new ShortUrl(sUrl, longUrl, ttlMillis));
        return sUrl;
    }

    /**
     * Resolve a short URL back to its original long URL.
     * Returns null if the URL does not exist, has been deactivated, or has expired.
     */
    public String getLongUrl(String shortUrl) {
        ShortUrl shortUrlObj = urlManager.getUrl(shortUrl);
        if (shortUrlObj == null)          return null;  // not found
        if (!shortUrlObj.isActive())      return null;  // soft-deleted
        if (shortUrlObj.isExpired())      return null;  // TTL passed
        return shortUrlObj.getLongUrl();
    }
}

