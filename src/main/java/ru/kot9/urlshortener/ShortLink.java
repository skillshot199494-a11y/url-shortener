package ru.kot9.urlshortener;

public class ShortLink {

    private final String code;
    private final String originalUrl;
    private int clicks;

    public ShortLink(String code, String originalUrl) {
        this.code = code;
        this.originalUrl = originalUrl;
        this.clicks = 0;
    }

    public String getCode() {
        return code;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public int getClicks() {
        return clicks;
    }

    public void incrementClicks() {
        clicks++;
    }
}
