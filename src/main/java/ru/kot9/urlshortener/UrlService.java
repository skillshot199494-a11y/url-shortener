package ru.kot9.urlshortener;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class UrlService {
    private final Map<String, ShortLink> links = new HashMap<>();

    public Map<String, String> createShortUrl(CreateShortUrlRequest request) {
        String originalUrl = request.originalUrl();

        if (originalUrl == null || originalUrl.isBlank()) {
            return Map.of("error", "Original URL is required");
        }

        if (!originalUrl.startsWith("http://") && !originalUrl.startsWith("https://")) {
            return Map.of("error", "Original URL must start with http:// or https://");
        }

        String code;

        if (request.customCode() == null || request.customCode().isBlank()) {
            code = UUID.randomUUID().toString().substring(0, 6);
        } else {
            code = request.customCode();
        }

        if (!code.matches("[a-zA-Z0-9_-]{3,20}")) {
            return Map.of("error", "Code must be 3-20 characters" +
                            " and contain only letters, numbers, '-' or '_'");
        }

        if (links.containsKey(code)) {
            return Map.of("error", "Code already exists");
        }

        links.put(code, new ShortLink(code, originalUrl));

        return Map.of(
                "code", code,
                "shortUrl", "http://localhost:8080/api/links/" + code,
                "originalUrl", originalUrl
        );
    }

    public String getOriginalUrl(String code) {
        ShortLink shortLink = links.get(code);

        if (shortLink == null) {
            return null;
        }

        return shortLink.getOriginalUrl();
    }

    public void incrementClicks(String code) {
        ShortLink shortLink = links.get(code);

        if (shortLink != null) {
            shortLink.incrementClicks();
        }
    }

    public Map<String, Object> getStats(String code) {
        ShortLink shortLink = links.get(code);

        if (shortLink == null) {
            return  Map.of("error", "Link not found");
        }

        return Map.of(
                "code", code,
                "originalUrl", shortLink.getOriginalUrl(),
                "clicks", shortLink.getClicks()
        );
    }
}
