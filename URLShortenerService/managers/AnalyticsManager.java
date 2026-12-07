package managers;

import java.util.concurrent.ConcurrentHashMap;

import entities.Analytics;

/**
 * Owns the in-memory analytics store.
 * Centralises all read/write access to Analytics objects so that
 * no other class needs to hold a reference to the map directly.
 */
public class AnalyticsManager {
    private final ConcurrentHashMap<String, Analytics> analyticsMap = new ConcurrentHashMap<>();

    public void addAnalytics(String shortUrl, Analytics analyticsObj) {
        analyticsMap.put(shortUrl, analyticsObj);
    }

    public Analytics getAnalytics(String shortUrl) {
        return analyticsMap.get(shortUrl);
    }

    /** Records a new access timestamp for the given short URL. */
    public void addAccessTimestamp(String shortUrl, Long timestamp) {
        Analytics analytics = analyticsMap.get(shortUrl);
        if (analytics != null) {
            analytics.addAccessTimestamp(timestamp);
        }
    }

    /** Returns the total number of times the short URL has been accessed. */
    public int getCount(String shortUrl) {
        Analytics analytics = analyticsMap.get(shortUrl);
        return analytics != null ? analytics.getAccessTimestamps().size() : 0;
    }
}

