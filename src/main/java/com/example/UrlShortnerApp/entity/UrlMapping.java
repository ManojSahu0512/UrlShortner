package com.example.UrlShortnerApp.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;
@Data

@Entity
@Table(name = "url_mapping", indexes = {
        @Index(name = "idx_short_code", columnList = "shortCode", unique = true)
})
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String longUrl;

    @Column(nullable = false, unique = true, length = 20)
    private String shortCode;  // custom or generated

    @Column
    private Long userId;       // optional user concept

    @Column
    private Instant expiration;  // null = never expires

    @Column(nullable = false)
    private Instant createdAt = Instant.now();


}