package com.zigzagcareers.weather.exception;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
public class WeatherUnavailableExceptionTest {

  @Test
  void shouldCreateWithMessage() {
    WeatherUnavailableException ex = new WeatherUnavailableException("unavailable");
    assertEquals("unavailable", ex.getMessage());
  }
}
