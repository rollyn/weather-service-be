package com.zigzagcareers.weather.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.zigzagcareers.weather.config.CacheConfig;
import com.zigzagcareers.weather.dto.WeatherResponse;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

@ExtendWith(MockitoExtension.class)
public class WeatherCacheFacadeTest {

  @Test
  void shouldReturnSavedValueFromSaveLastGood() {
    WeatherCacheFacade facade = new WeatherCacheFacade(mock(CacheManager.class));
    WeatherResponse response = new WeatherResponse(8, 24);

    WeatherResponse result = facade.saveLastGood("Melbourne", response);
    assertEquals(response, result);
  }

  @Test
  void shouldReadLastGoodFromCache() {
    CacheManager cacheManager = mock(CacheManager.class);
    Cache cache = mock(Cache.class);
    WeatherCacheFacade facade = new WeatherCacheFacade(cacheManager);
    WeatherResponse response = new WeatherResponse(10, 20);
    when(cacheManager.getCache(CacheConfig.WEATHER_LAST_GOOD_CACHE)).thenReturn(cache);
    when(cache.get("melbourne", WeatherResponse.class)).thenReturn(response);

    WeatherResponse result = facade.getLastGood("Melbourne");
    assertEquals(response, result);
    verify(cache).get("melbourne", WeatherResponse.class);
  }

  @Test
  void shouldReturnNullWhenCacheIsMissing() {
    CacheManager cacheManager = mock(CacheManager.class);
    WeatherCacheFacade facade = new WeatherCacheFacade(cacheManager);
    when(cacheManager.getCache(CacheConfig.WEATHER_LAST_GOOD_CACHE)).thenReturn(null);

    WeatherResponse result = facade.getLastGood("Melbourne");
    assertNull(result);
  }
}
