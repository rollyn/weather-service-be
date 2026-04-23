package com.zigzagcareers.weather.service;

import com.zigzagcareers.weather.config.CacheConfig;
import com.zigzagcareers.weather.dto.WeatherResponse;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;

@Component
public class WeatherCacheFacade {

  private final CacheManager cacheManager;

  public WeatherCacheFacade(CacheManager cacheManager) {
    this.cacheManager = cacheManager;
  }

  @CachePut(cacheNames = CacheConfig.WEATHER_LAST_GOOD_CACHE, key = "#city.toLowerCase()")
  public WeatherResponse saveLastGood(String city, WeatherResponse response) {
    return response;
  }

  public WeatherResponse getLastGood(String city) {
    Cache cache = cacheManager.getCache(CacheConfig.WEATHER_LAST_GOOD_CACHE);
    return cache != null ? cache.get(city.toLowerCase(), WeatherResponse.class) : null;
  }
}
