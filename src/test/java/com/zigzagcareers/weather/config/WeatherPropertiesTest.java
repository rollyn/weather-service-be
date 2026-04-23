package com.zigzagcareers.weather.config;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
public class WeatherPropertiesTest {

  @Test
  void shouldExposeRecordValues() {
    WeatherProperties.ProviderProperties weatherStack =
        new WeatherProperties.ProviderProperties("stack.example.com", "stack-key", "/current");
    WeatherProperties.ProviderProperties openWeather =
        new WeatherProperties.ProviderProperties("open.example.com", "open-key", "/weather");
    WeatherProperties properties =
        new WeatherProperties("melbourne", 500, weatherStack, openWeather);

    assertEquals("melbourne", properties.defaultCity());
    assertEquals(500, properties.providerTimeoutMillis());
    assertEquals("stack.example.com", properties.weatherStack().baseUrl());
    assertEquals("stack-key", properties.weatherStack().apiKey());
    assertEquals("/current", properties.weatherStack().path());
    assertEquals("open.example.com", properties.openWeatherMap().baseUrl());
    assertEquals("open-key", properties.openWeatherMap().apiKey());
    assertEquals("/weather", properties.openWeatherMap().path());
  }
}
