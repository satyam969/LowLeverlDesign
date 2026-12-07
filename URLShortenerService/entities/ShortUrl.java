package entities;

/**
 * Represents a shortened URL entry.
 *
 * Supports TTL (time-to-live) via expiresAt:
 *   -1  → URL never expires
 *   > 0 → epoch ms after which the URL is considered expired
 *
 * isActive allows soft-deletion without losing analytics history.
 */
public class ShortUrl {
    private final String surlId;
    private final String longUrl;
    private final long createdAt;    // epoch ms when created
    private final long expiresAt;    // epoch ms of expiry; -1 = never
    private boolean isActive;

    /** Creates a permanent (non-expiring) short URL. */
    public ShortUrl(String surlId, String longUrl) {
        this.surlId = surlId;
        this.longUrl = longUrl;
        this.createdAt = System.currentTimeMillis();
        this.expiresAt = -1;
        this.isActive = true;
    }

    /** Creates a short URL that expires after {@code ttlMillis} milliseconds. */
    public ShortUrl(String surlId, String longUrl, long ttlMillis) {
        this.surlId = surlId;
        this.longUrl = longUrl;
        this.createdAt = System.currentTimeMillis();
        this.expiresAt = this.createdAt + ttlMillis;
        this.isActive = true;
    }

    /** Returns true if the URL has passed its expiry time. */
    public boolean isExpired() {
        return expiresAt != -1 && System.currentTimeMillis() > expiresAt;
    }

    public String getSurlId()   { return surlId; }
    public String getLongUrl()  { return longUrl; }
    public long getCreatedAt()  { return createdAt; }
    public long getExpiresAt()  { return expiresAt; }
    public boolean isActive()   { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }
}
