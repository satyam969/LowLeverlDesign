package entities;

import java.util.concurrent.ConcurrentLinkedDeque;

public class Analytics {
    ConcurrentLinkedDeque<Long> accessTimestamps = new ConcurrentLinkedDeque<>();
    public void addAccessTimestamp(Long timestamp) {
        accessTimestamps.add(timestamp);
    }
    public ConcurrentLinkedDeque<Long> getAccessTimestamps() {
        return accessTimestamps;
    }
}
