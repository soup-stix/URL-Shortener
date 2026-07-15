package org.example.redirect.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.entities.UrlMapping;
import org.example.common.exception.ResourceNotFoundException;
import org.example.common.service.RedisService;
import org.example.common.service.UrlService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedirectService {

    private final RedisService redisService;
    private final UrlService urlService;

    public String resolve(String shortCode) {

        Optional<String> cached =
                redisService.get(shortCode);

        if (cached.isPresent()) {

            log.info("Redis HIT {}", shortCode);

            return cached.get();
        }

        log.info("Redis MISS {}", shortCode);

        UrlMapping mapping =
                urlService.findById(shortCode)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Short URL not found"));

        redisService.put(
                shortCode,
                mapping.getOriginalUrl()
        );

        return mapping.getOriginalUrl();
    }
}
