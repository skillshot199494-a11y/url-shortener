package ru.kot9.urlshortener;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/links")
public class UrlController {

        private final Map<String, String> links = new HashMap<>();

        @PostMapping
        public Map<String, String> createShortUrl(@RequestBody CreateShortUrlRequest request) {
            String code = UUID.randomUUID().toString().substring(0, 6);

            links.put(code, request.originalUrl());

            return Map.of(
                    "code", code,
                    "shortUrl", "http://localhost:8080/api/links/" + code,
                    "originalUrl", request.originalUrl()
            );
        }

        @GetMapping("/{code}")
        public Map<String, String> getOriginalUrl(@PathVariable String code) {
            String originalUrl = links.get(code);

            if (originalUrl == null) {
                return Map.of("error", "Link not found");
            }

            return Map.of(
                    "code", code,
                    "originalUrl", originalUrl
            );
        }
}
