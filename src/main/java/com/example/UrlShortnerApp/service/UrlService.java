package com.example.UrlShortnerApp.service;


import com.example.UrlShortnerApp.dto.UrlCreateRequest;
import com.example.UrlShortnerApp.entity.UrlMapping;
import com.example.UrlShortnerApp.repository.UrlMappingRepository;
import com.example.UrlShortnerApp.util.CodeGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class UrlService {

    private final UrlMappingRepository repo;

    public UrlService(UrlMappingRepository repo) {
        this.repo = repo;
    }

    // Create short URL
    public String createShortUrl(UrlCreateRequest req) {

        // custom URL
        if (req.getCustomUrl() != null && !req.getCustomUrl().isBlank()) {
            if (repo.findByShortCode(req.getCustomUrl()).isPresent()) {
                throw new RuntimeException("Custom URL already exists");
            }

            UrlMapping map = new UrlMapping();
            map.setShortCode(req.getCustomUrl());
            map.setLongUrl(req.getLongUrl());

            if (req.getExpirationInSeconds() != null) {
                map.setExpiration(Instant.now().plusSeconds(req.getExpirationInSeconds()));
            }

            repo.save(map);
            return req.getCustomUrl();
        }

        // auto-generated URL
        for (int i = 0; i < 5; i++) {
            String code = CodeGenerator.generate(7);  // 7 chars = 3.5 trillion capacity

            UrlMapping map = new UrlMapping();
            map.setShortCode(code);
            map.setLongUrl(req.getLongUrl());

            if (req.getExpirationInSeconds() != null) {
                map.setExpiration(Instant.now().plusSeconds(req.getExpirationInSeconds()));
            }

            try {
                repo.save(map);
                return code;
            } catch (DataIntegrityViolationException e) {
                // collision → try again
            }
        }

        throw new RuntimeException("Failed to generate unique short URL");
    }

    // Resolve short URL → long URL
    public Optional<String> resolveUrl(String code) {
        return repo.findByShortCode(code)
                .filter(m -> m.getExpiration() == null || m.getExpiration().isAfter(Instant.now()))
                .map(UrlMapping::getLongUrl);
    }
}
