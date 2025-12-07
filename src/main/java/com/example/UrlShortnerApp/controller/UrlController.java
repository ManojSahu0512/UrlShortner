package com.example.UrlShortnerApp.controller;

import com.example.UrlShortnerApp.dto.UrlCreateRequest;
import com.example.UrlShortnerApp.service.UrlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/url")
public class UrlController {

    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    // POST: Create short URL
    @PostMapping
    public ResponseEntity<?> create(@RequestBody UrlCreateRequest req) {

        return ResponseEntity.ok(service.createShortUrl(req));
    }

    // GET: Resolve short → long URL
    @GetMapping("/{shortCode}")
    public ResponseEntity<?> resolve(@PathVariable String shortCode) {
        return service.resolveUrl(shortCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
