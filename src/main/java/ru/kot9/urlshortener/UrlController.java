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
        public void redirectToOriginalUrl(@PathVariable String code,
                                          jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
            String originalUrl = links.get(code);

            if (originalUrl == null) {
                response.setStatus(404);
                response.getWriter().write("Link not found");
                return;
            }

            response.sendRedirect(originalUrl);
        }
}
