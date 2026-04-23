package com.zigzagcareers.weather.service;

import com.zigzagcareers.weather.config.CacheConfig;
import com.zigzagcareers.weather.dto.WeatherResponse;
import com.zigzagcareers.weather.exception.WeatherUnavailableException;
import com.zigzagcareers.weather.mapper.WeatherMapper;
import java.util.concurrent.CompletableFuture;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class WeatherService {

  private final WeatherProviderExecutor providerExecutor;
  private final WeatherCacheFacade cacheFacade;
  private final WeatherMapper mapper;

  public WeatherService(
      WeatherProviderExecutor providerExecutor,
      WeatherCacheFacade cacheFacade,
      WeatherMapper mapper) {
    this.providerExecutor = providerExecutor;
    this.cacheFacade = cacheFacade;
    this.mapper = mapper;
  }

  @Async
  @Cacheable(cacheNames = CacheConfig.WEATHER_FRESH_CACHE, key = "#city.toLowerCase()")
  public CompletableFuture<WeatherResponse> getWeather(String city) {

    try {
      WeatherResponse response = mapper.toResponse(providerExecutor.fetch(city));
      cacheFacade.saveLastGood(city, response);
      return CompletableFuture.completedFuture(response);
    } catch (Exception ex) {
      WeatherResponse cached = cacheFacade.getLastGood(city);
      if (cached != null) {
        return CompletableFuture.completedFuture(cached);
      }
      throw new WeatherUnavailableException("Weather data is currently unavailable");
    }
  }
}
