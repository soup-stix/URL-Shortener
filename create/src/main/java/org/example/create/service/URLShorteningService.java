package org.example.create.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.entities.Counter;
import org.example.common.entities.UrlMapping;
import org.example.common.exception.DatabaseException;
import org.example.common.exception.DuplicateAliasException;
import org.example.common.exception.InvalidTtlException;
import org.example.common.service.CounterService;
import org.example.common.service.UrlService;
import org.example.common.utils.Base62Encoder;
import org.example.common.utils.Feistel42;
import org.example.create.properties.UrlProperties;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class URLShorteningService {

    private static final String URL_COUNTER = "url_sequence";

    private final UrlProperties urlProperties;

    private final CounterService counterService;
    private final UrlService urlService;

    /**
     * Atomically allocates the next sequence number.
     */
    private long nextSequence() {

        Counter counter = counterService.incrementAndGet(URL_COUNTER);

        return counter.getValue();
    }

    /**
     * Creates a shortened URL.
     */
    public String shorten(String url, String alias, String ttl) {

        if (alias != null && !alias.isBlank()) {

            if (urlService.exists(alias)) {
                throw new DuplicateAliasException(
                        "Alias already exists.");
            }

            UrlMapping mapping = UrlMapping.builder()
                    .shortCode(alias)
                    .originalUrl(url)
                    .createdAt(Instant.now())
                    .expiresAt(computeExpiry(ttl))
                    .build();

            try {
                urlService.insert(mapping);
            } catch (Exception ex) {
                throw new DatabaseException(
                        "Failed to persist URL mapping",
                        ex
                );
            }

            return alias;
        }

        // 1. Allocate sequence
        long sequence = nextSequence();

        log.debug("Allocated sequence {}", sequence);

        // 2. Obfuscate sequence
        long encrypted = Feistel42.encrypt(sequence);

        log.debug("Encrypted sequence {}", encrypted);

        // 3. Convert to Base62
        String shortCode = Base62Encoder.encode(encrypted);

        // 4. Persist
        UrlMapping mapping = UrlMapping.builder()
                .shortCode(shortCode)
                .originalUrl(url)
                .createdAt(Instant.now())
                .expiresAt(computeExpiry(ttl))
                .build();

        try {
            urlService.insert(mapping);
        } catch (Exception ex) {
            throw new DatabaseException(
                    "Failed to persist URL mapping",
                    ex
            );
        }

        log.info("Created short URL {} -> {}", shortCode, url);

        return shortCode;
    }

    private Instant computeExpiry(String ttl) {

        Duration requestedTtl = parseTtl(ttl);

        if (requestedTtl == null) {

            if (urlProperties.isAllowPermanent()) {
                return null;
            }

            requestedTtl = urlProperties.getDefaultTtl();
        }

        if (requestedTtl.compareTo(urlProperties.getMaxTtl()) > 0) {
            throw new InvalidTtlException(
                    "TTL exceeds maximum allowed of "
                            + urlProperties.getMaxTtl()
            );
        }

        return Instant.now().plus(requestedTtl);
    }

    private Duration parseTtl(String ttl) {

        if (ttl == null || ttl.isBlank()) {
            return null;
        }

        try {
            return DurationStyle.detectAndParse(ttl);
        } catch (IllegalArgumentException ex) {
            throw new InvalidTtlException(
                    "Invalid TTL. Examples: 30m, 12h, 7d, 365d."
            );
        }
    }
}