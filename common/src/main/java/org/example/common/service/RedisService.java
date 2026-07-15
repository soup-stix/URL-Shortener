package org.example.common.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final StringRedisTemplate redisTemplate;

    private static final Duration TTL = Duration.ofHours(24);

    public Optional<String> get(String shortCode) {

        return Optional.ofNullable(
                redisTemplate.opsForValue().get(shortCode)
        );
    }

    public void put(String shortCode, String url) {

        redisTemplate.opsForValue()
                .set(shortCode, url, TTL);
    }
}
