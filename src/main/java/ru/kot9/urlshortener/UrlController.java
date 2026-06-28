package ru.kot9.urlshortener;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/links")
public class UrlController {

        private final Map<String, String> links = new HashMap<>();
        private final Map<String, Integer> clicks = new HashMap<>();

        @PostMapping
        public ResponseEntity<Map<String, String>> createShortUrl(@RequestBody CreateShortUrlRequest request) {
            String originalUrl = request.originalUrl();

            if (originalUrl == null || originalUrl.isBlank()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Original URL is required")
                );
            }

            if (!originalUrl.startsWith("http://") && !originalUrl.startsWith("https://")) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Original URL must start with http:// or https://")
                );
            }

            String code;

            if (request.customCode() == null || request.customCode().isBlank()) {
                code = UUID.randomUUID().toString().substring(0, 6);
            } else {
                code = request.customCode();
            }

            if (!code.matches("[a-zA-Z0-9_-]{3,20}")) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Code must be 3-20 characters" +
                                " and contain only letters, numbers, '-' or '_'")
                );
            }

            if (links.containsKey(code)) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Code already exists")
                );
            }

            links.put(code, originalUrl);
            clicks.put(code, 0);

            return ResponseEntity.ok(
                    Map.of(
                            "code", code,
                            "shortUrl", "http://localhost:8080/api/links/" + code,
                            "originalUrl", originalUrl
                    )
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
