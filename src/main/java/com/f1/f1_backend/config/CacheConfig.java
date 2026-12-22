package com.f1.f1_backend.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

/**
 * Replaces Spring Boot's CaffeineCacheManager auto-config so each cache
 * can carry its own TTL instead of sharing one global spec.
 *
 * TTL table (matches LiveDataService @Cacheable annotations):
 *   5 min  → sessions, meetings, starting-grid, session-result, drivers
 *   30 sec → laps, stints, race-control, champ-drivers, champ-teams, pits
 *   10 sec → intervals, positions, weather
 *    4 sec → liveTiming  (legacy OpenF1Service fan-out)
 */
@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager manager = new SimpleCacheManager();
        manager.setCaches(List.of(
                // 5-minute caches — rarely-changing reference data
                build("live-sessions",        Duration.ofMinutes(5)),
                build("live-meetings",         Duration.ofMinutes(5)),
                build("live-starting-grid",    Duration.ofMinutes(5)),
                build("live-session-result",   Duration.ofMinutes(5)),
                build("live-drivers",          Duration.ofMinutes(5)),

                // 30-second caches — updates happen per lap / pit stop
                build("live-laps",             Duration.ofSeconds(30)),
                build("live-stints",           Duration.ofSeconds(30)),
                build("live-race-control",     Duration.ofSeconds(30)),
                build("live-champ-drivers",    Duration.ofSeconds(30)),
                build("live-champ-teams",      Duration.ofSeconds(30)),
                build("live-pits",             Duration.ofSeconds(30)),

                // 10-second caches — near-real-time telemetry
                build("live-intervals",        Duration.ofSeconds(10)),
                build("live-positions",        Duration.ofSeconds(10)),
                build("live-weather",          Duration.ofSeconds(10)),

                // Legacy cache used by OpenF1Service.buildLiveTiming()
                build("liveTiming",            Duration.ofSeconds(4))
        ));
        return manager;
    }

    private static CaffeineCache build(String name, Duration ttl) {
        return new CaffeineCache(name,
                Caffeine.newBuilder()
                        .expireAfterWrite(ttl)
                        .maximumSize(500)
                        .recordStats()
                        .build());
    }
}
