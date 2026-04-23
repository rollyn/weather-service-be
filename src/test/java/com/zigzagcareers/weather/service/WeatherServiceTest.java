package com.zigzagcareers.weather.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.zigzagcareers.weather.domain.WeatherData;
import com.zigzagcareers.weather.dto.WeatherResponse;
import com.zigzagcareers.weather.exception.WeatherUnavailableException;
import com.zigzagcareers.weather.mapper.WeatherMapper;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
public class WeatherServiceTest {

  @Test
  void shouldFetchAndCacheLatestWeather() {
    WeatherProviderExecutor providerExecutor = mock(WeatherProviderExecutor.class);
    WeatherCacheFacade cacheFacade = mock(WeatherCacheFacade.class);
    WeatherMapper mapper = mock(WeatherMapper.class);
    WeatherService service = new WeatherService(providerExecutor, cacheFacade, mapper);
    WeatherData data = new WeatherData(23, 14);
    WeatherResponse mapped = new WeatherResponse(14, 23);
    when(providerExecutor.fetch("Melbourne")).thenReturn(data);
    when(mapper.toResponse(data)).thenReturn(mapped);

    CompletableFuture<WeatherResponse> result = service.getWeather("Melbourne");

    assertSame(mapped, result.join());
    verify(cacheFacade).saveLastGood("Melbourne", mapped);
  }

  @Test
  void shouldReturnCachedValueWhenProviderFails() {
    WeatherProviderExecutor providerExecutor = mock(WeatherProviderExecutor.class);
    WeatherCacheFacade cacheFacade = mock(WeatherCacheFacade.class);
    WeatherMapper mapper = mock(WeatherMapper.class);
    WeatherService service = new WeatherService(providerExecutor, cacheFacade, mapper);
    when(providerExecutor.fetch("Melbourne")).thenThrow(new RuntimeException("down"));
    WeatherResponse cached = new WeatherResponse(10, 19);
    when(cacheFacade.getLastGood("Melbourne")).thenReturn(cached);

    CompletableFuture<WeatherResponse> result = service.getWeather("Melbourne");
    assertEquals(cached, result.join());
  }

  @Test
  void shouldThrowWhenProviderFailsAndCacheIsEmpty() {
    WeatherProviderExecutor providerExecutor = mock(WeatherProviderExecutor.class);
    WeatherCacheFacade cacheFacade = mock(WeatherCacheFacade.class);
    WeatherMapper mapper = mock(WeatherMapper.class);
    WeatherService service = new WeatherService(providerExecutor, cacheFacade, mapper);
    when(providerExecutor.fetch("Melbourne")).thenThrow(new RuntimeException("down"));
    when(cacheFacade.getLastGood("Melbourne")).thenReturn(null);

    WeatherUnavailableException ex =
        assertThrows(WeatherUnavailableException.class, () -> service.getWeather("Melbourne"));
    assertEquals("Weather data is currently unavailable", ex.getMessage());
  }
}
