package ru.kot9.urlshortener;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/links")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createShortUrl(@RequestBody CreateShortUrlRequest request) {

        Map<String, String> result = urlService.createShortUrl(request);

        if (result.containsKey("error")) {
            return ResponseEntity.badRequest().body(result);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{code}")
    public void redirectToOriginalUrl(@PathVariable String code,
                                      jakarta.servlet.http.HttpServletResponse response) throws IOException {
        String originalUrl = urlService.getOriginalUrl(code);

        if (originalUrl == null) {
            response.setStatus(404);
            response.getWriter().write("Link not found");
            return;
        }

        urlService.incrementClicks(code);
        response.sendRedirect(originalUrl);
    }

    @GetMapping("/{code}/stats")
    public ResponseEntity<Map<String, Object>> getStats(@PathVariable String code) {
        Map<String, Object> stats = urlService.getStats(code);

        if (stats.containsKey("error")) {
            return ResponseEntity.status(404).body(stats);
        }

        return ResponseEntity.ok(stats);
    }
}
