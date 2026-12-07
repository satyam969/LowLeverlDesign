package managers;

import java.util.concurrent.ConcurrentHashMap;

import entities.ShortUrl;

public class UrlManager {
    ConcurrentHashMap<String, ShortUrl> urlMap = new ConcurrentHashMap<>();
    
    public void addUrl(String shortUrl, ShortUrl shortUrlObj) {
        urlMap.put(shortUrl, shortUrlObj);
    }

    public ShortUrl getUrl(String shortUrl) {
        return urlMap.get(shortUrl);
    }  
}
