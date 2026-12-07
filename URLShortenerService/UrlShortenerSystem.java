import entities.Analytics;
import services.AnalyticsService;
import services.UrlShortenerService;

public class UrlShortenerSystem {
    private final UrlShortenerService urlShortenerService;
    private final AnalyticsService analyticsService;

    public UrlShortenerSystem(UrlShortenerService urlShortenerService, AnalyticsService analyticsService) {
        this.urlShortenerService = urlShortenerService;
        this.analyticsService = analyticsService;
    }

    public String shortenUrl(String longUrl) {
        String shortUrl = urlShortenerService.shortenUrl(longUrl);
        analyticsService.addAnalytics(shortUrl, new Analytics());
        return shortUrl;
    }

    /** Shorten a URL with a TTL — it will stop resolving after ttlMillis ms. */
    public String shortenUrlWithTTL(String longUrl, long ttlMillis) {
        String shortUrl = urlShortenerService.shortenUrl(longUrl, ttlMillis);
        analyticsService.addAnalytics(shortUrl, new Analytics());
        return shortUrl;
    }

    public String getLongUrl(String shortUrl) {
        String longUrl = urlShortenerService.getLongUrl(shortUrl);
        if (longUrl != null) {
            analyticsService.addAccessTimestamp(shortUrl, System.currentTimeMillis());
        }
        return longUrl;
    }

    public Analytics getAnalytics(String shortUrl) {
        return analyticsService.getAnalytics(shortUrl);
    }

    public int getAccessCount(String shortUrl) {
        return analyticsService.getCount(shortUrl);
    }
}

