package com.zigzagcareers.weather.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.zigzagcareers.weather.domain.WeatherData;
import com.zigzagcareers.weather.exception.ProviderUnavailableException;
import com.zigzagcareers.weather.provider.WeatherProvider;
import java.util.List;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
public class WeatherProviderExecutorTest {

  @Test
  void shouldReturnFirstSuccessfulProviderResponse() {
    WeatherProvider first = mock(WeatherProvider.class);
    WeatherProvider second = mock(WeatherProvider.class);
    WeatherData expected = new WeatherData(18, 12);
    when(first.fetch("melbourne")).thenReturn(expected);

    WeatherData actual = new WeatherProviderExecutor(List.of(first, second)).fetch("melbourne");
    assertSame(expected, actual);
  }

  @Test
  void shouldFallbackToNextProviderWhenFirstFails() {
    WeatherProvider first = mock(WeatherProvider.class);
    WeatherProvider second = mock(WeatherProvider.class);
    when(first.fetch("melbourne")).thenThrow(new ProviderUnavailableException("first down"));
    WeatherData expected = new WeatherData(16, 9);
    when(second.fetch("melbourne")).thenReturn(expected);

    WeatherData actual = new WeatherProviderExecutor(List.of(first, second)).fetch("melbourne");
    assertSame(expected, actual);
  }

  @Test
  void shouldThrowLastProviderExceptionWhenAllFail() {
    WeatherProvider first = mock(WeatherProvider.class);
    WeatherProvider second = mock(WeatherProvider.class);
    when(first.fetch("melbourne")).thenThrow(new ProviderUnavailableException("first down"));
    ProviderUnavailableException last = new ProviderUnavailableException("second down");
    when(second.fetch("melbourne")).thenThrow(last);

    ProviderUnavailableException ex =
        assertThrows(
            ProviderUnavailableException.class,
            () -> new WeatherProviderExecutor(List.of(first, second)).fetch("melbourne"));

    assertSame(last, ex);
  }

  @Test
  void shouldThrowDefaultExceptionWhenNoProvidersConfigured() {
    ProviderUnavailableException ex =
        assertThrows(
            ProviderUnavailableException.class,
            () -> new WeatherProviderExecutor(List.of()).fetch("melbourne"));
    assertEquals("No weather provider available", ex.getMessage());
  }
}
