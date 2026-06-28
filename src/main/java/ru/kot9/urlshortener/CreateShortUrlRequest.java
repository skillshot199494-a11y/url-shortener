package ru.kot9.urlshortener;

public record CreateShortUrlRequest(
        String originalUrl,
        String customCode
) {
}
