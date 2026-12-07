package services;

import entities.Analytics;
import managers.AnalyticsManager;

/**
 * Service layer for analytics operations.
 *
 * Previously held its own ConcurrentHashMap<String, Analytics> which was a
 * duplicate of the one in AnalyticsManager — two sources of truth for the same
 * data. Fixed by injecting AnalyticsManager and delegating all storage
 * operations to it. The service layer is now purely orchestration logic.
 */
public class AnalyticsService {
    private final AnalyticsManager analyticsManager;

    public AnalyticsService(AnalyticsManager analyticsManager) {
        this.analyticsManager = analyticsManager;
    }

    public void addAnalytics(String shortUrl, Analytics analyticsObj) {
        analyticsManager.addAnalytics(shortUrl, analyticsObj);
    }

    public Analytics getAnalytics(String shortUrl) {
        return analyticsManager.getAnalytics(shortUrl);
    }

    public void addAccessTimestamp(String shortUrl, Long timestamp) {
        analyticsManager.addAccessTimestamp(shortUrl, timestamp);
    }

    public int getCount(String shortUrl) {
        return analyticsManager.getCount(shortUrl);
    }
}

