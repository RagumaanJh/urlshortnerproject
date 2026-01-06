package com.backend.urlshortner.service;

import com.backend.urlshortner.entity.ShortUrl;
import com.backend.urlshortner.exception.UrlExpiredException;
import com.backend.urlshortner.exception.UrlNotFoundException;
import com.backend.urlshortner.repository.ShortUrlRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class UrlShortenerService {

    private final ShortUrlRepository repository;
    private static final String CHAR_SET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;

    public UrlShortenerService(ShortUrlRepository repository) {
        this.repository = repository;
    }



    public ShortUrl getShortUrl(String shortCode) {

        ShortUrl shortUrl = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found"));

        if (shortUrl.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlExpiredException("Short URL has expired");
        }

        return shortUrl; // ✅ Entity
    }



    public ShortUrl createShortUrl(String originalUrl) {

        String shortCode = generateShortCode();

        LocalDateTime now = LocalDateTime.now();

        ShortUrl shortUrl = ShortUrl.builder()
                .originalUrl(originalUrl)
                .shortCode(shortCode)
                .createdAt(now)
                .expiresAt(now.plusDays(7))
                .build();

        return repository.save(shortUrl);
    }


    private String generateShortCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CHAR_SET.charAt(random.nextInt(CHAR_SET.length())));
        }
        return sb.toString();
    }
}
