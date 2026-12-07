import managers.AnalyticsManager;
import managers.UrlManager;
import services.AnalyticsService;
import services.UrlShortenerService;
import strategy.Base62Strategy;
import strategy.ShortenerStrategy;

public class Demo {
    public static void main(String[] args) throws InterruptedException {

        // --- Wiring / Dependency Injection ---
        UrlManager urlManager           = new UrlManager();
        AnalyticsManager analyticsManager = new AnalyticsManager();       // single source of truth
        ShortenerStrategy strategy      = new Base62Strategy();            // swapped from HashBased
        UrlShortenerService urlShortenerService = new UrlShortenerService(urlManager, strategy);
        AnalyticsService analyticsService       = new AnalyticsService(analyticsManager); // injected

        UrlShortenerSystem urlShortenerSystem = new UrlShortenerSystem(urlShortenerService, analyticsService);

        // --- Basic shortening (Base62) ---
        System.out.println("=== Base62 Shortening ===");
        String longUrl = "https://www.example.com/some/very/long/url";
        String shortUrl1 = urlShortenerSystem.shortenUrl(longUrl);
        System.out.println("Short URL 1 : " + shortUrl1);

        String shortUrl2 = urlShortenerSystem.shortenUrl(longUrl);
        System.out.println("Short URL 2 : " + shortUrl2 + "  (different code — counter incremented)");

        String retrieved = urlShortenerSystem.getLongUrl(shortUrl1);
        System.out.println("Resolved    : " + retrieved);

        // --- Analytics ---
        System.out.println("\n=== Analytics ===");
        urlShortenerSystem.getLongUrl(shortUrl1);
        urlShortenerSystem.getLongUrl(shortUrl1);
        urlShortenerSystem.getLongUrl(shortUrl1);
        System.out.println("Access count for " + shortUrl1 + " : " + urlShortenerSystem.getAccessCount(shortUrl1));

        // --- TTL Demo ---
        System.out.println("\n=== TTL / Expiry Demo ===");
        String promoUrl = urlShortenerSystem.shortenUrlWithTTL(
                "https://promo.example.com/flash-sale", 2000L); // expires in 2 seconds
        System.out.println("Short URL (2s TTL) : " + promoUrl);
        System.out.println("Immediate resolve  : " + urlShortenerSystem.getLongUrl(promoUrl));
        System.out.println("Waiting 3 seconds...");
        Thread.sleep(3000);
        System.out.println("After expiry       : " + urlShortenerSystem.getLongUrl(promoUrl)); // null
    }
}

