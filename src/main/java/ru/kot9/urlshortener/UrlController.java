package ru.kot9.urlshortener;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/links")
public class UrlController {

        private final Map<String, String> links = new HashMap<>();
        private final Map<String, Integer> clicks = new HashMap<>();

        @PostMapping
        public Map<String, String> createShortUrl(@RequestBody CreateShortUrlRequest request) {
            String code = UUID.randomUUID().toString().substring(0, 6);

            links.put(code, request.originalUrl());
            clicks.put(code, 0);

            return Map.of(
                    "code", code,
                    "shortUrl", "http://localhost:8080/api/links/" + code,
                    "originalUrl", request.originalUrl()
            );
        }

        @GetMapping("/{code}")
        public void redirectToOriginalUrl(@PathVariable String code,
                                          jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
            String originalUrl = links.get(code);

            if (originalUrl == null) {
                response.setStatus(404);
                response.getWriter().write("Link not found");
                return;
            }

            clicks.put(code, clicks.getOrDefault(code, 0) + 1);
            response.sendRedirect(originalUrl);
        }

        @GetMapping("/{code}/status")
        public Map<String, Object> getStatus(@PathVariable String code) {
            String originalUrl = links.get(code);

            if (originalUrl == null) {
                return Map.of("error", "Link not found");
            }

            return Map.of(
                    "code", code,
                    "originalUrl", originalUrl,
                    "clicks", clicks.getOrDefault(code, 0)
            );
        }
}
