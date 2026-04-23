package com.zigzagcareers.weather.config;

import java.time.Duration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@Configuration
@EnableCaching
public class CacheConfig {

  public static final String WEATHER_FRESH_CACHE = "weather-fresh";
  public static final String WEATHER_LAST_GOOD_CACHE = "weather-last-good";

  @Bean
  @ConditionalOnProperty(name = "spring.cache.type", havingValue = "simple")
  public CacheManager simpleCacheManager() {
    return new ConcurrentMapCacheManager(WEATHER_FRESH_CACHE, WEATHER_LAST_GOOD_CACHE);
  }

  @Bean
  @ConditionalOnProperty(name = "spring.cache.type", havingValue = "redis")
  public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
    connectionFactory.getConnection().ping();

    RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig();
    RedisCacheConfiguration freshConfig = defaultConfig.entryTtl(Duration.ofSeconds(3));

    return RedisCacheManager.builder(connectionFactory)
        .withCacheConfiguration(WEATHER_FRESH_CACHE, freshConfig)
        .withCacheConfiguration(WEATHER_LAST_GOOD_CACHE, defaultConfig)
        .build();
  }
}
