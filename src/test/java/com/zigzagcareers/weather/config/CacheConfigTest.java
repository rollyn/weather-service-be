package com.zigzagcareers.weather.config;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@ExtendWith(MockitoExtension.class)
public class CacheConfigTest {

  private final CacheConfig cacheConfig = new CacheConfig();

  @Test
  void shouldCreateSimpleCacheManager() {
    CacheManager manager = cacheConfig.simpleCacheManager();

    assertNotNull(manager.getCache(CacheConfig.WEATHER_FRESH_CACHE));
    assertNotNull(manager.getCache(CacheConfig.WEATHER_LAST_GOOD_CACHE));
  }

  @Test
  void shouldCreateRedisCacheManagerAndPingConnection() {
    RedisConnectionFactory connectionFactory = mock(RedisConnectionFactory.class);
    RedisConnection connection = mock(RedisConnection.class);
    when(connectionFactory.getConnection()).thenReturn(connection);
    when(connection.ping()).thenReturn("PONG");

    CacheManager manager = cacheConfig.redisCacheManager(connectionFactory);

    verify(connection).ping();
    assertTrue(manager instanceof RedisCacheManager);
  }
}
