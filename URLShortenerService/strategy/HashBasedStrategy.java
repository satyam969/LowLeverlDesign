package strategy;

import managers.UrlManager;

public class HashBasedStrategy implements ShortenerStrategy {

    private UrlManager urlManager;

    public HashBasedStrategy(UrlManager urlManager) {
        this.urlManager = urlManager;
    }

    @Override
    public String generateShortUrl(String longUrl) {
        String baseHash = Integer.toHexString(longUrl.hashCode());
        String shortUrl = baseHash;
        int collisionCount = 0;

        // Collision resolution: append a counter until a unique URL is found
        while (urlManager.getUrl(shortUrl) != null) {
            collisionCount++;
            shortUrl = baseHash + collisionCount;
        }
        return shortUrl;
    }

}
