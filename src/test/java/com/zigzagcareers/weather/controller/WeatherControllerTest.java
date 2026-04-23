package com.zigzagcareers.weather.controller;

import com.zigzagcareers.weather.api.GlobalExceptionHandler;
import com.zigzagcareers.weather.dto.WeatherResponse;
import com.zigzagcareers.weather.exception.WeatherUnavailableException;
import com.zigzagcareers.weather.service.WeatherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class WeatherControllerTest {

  @Mock private WeatherService weatherService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    WeatherController controller = new WeatherController(weatherService);
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void shouldReturnWeatherSuccessfully() throws Exception {
    WeatherResponse response = new WeatherResponse(20, 29);

    when(weatherService.getWeather("melbourne"))
        .thenReturn(CompletableFuture.completedFuture(response));

    MvcResult mvcResult =
        mockMvc
            .perform(get("/v1/weather").param("city", "melbourne"))
            .andExpect(request().asyncStarted())
            .andReturn();

    mockMvc
        .perform(asyncDispatch(mvcResult))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.wind_speed").value(20))
        .andExpect(jsonPath("$.temperature_degrees").value(29));

    verify(weatherService).getWeather("melbourne");
  }

  @Test
  void shouldReturnServiceUnavailableWhenWeatherIsUnavailable() throws Exception {
    when(weatherService.getWeather("melbourne"))
        .thenReturn(
            CompletableFuture.failedFuture(
                new WeatherUnavailableException("Weather data is currently unavailable")));

    MvcResult mvcResult =
        mockMvc
            .perform(get("/v1/weather").param("city", "melbourne"))
            .andExpect(request().asyncStarted())
            .andReturn();

    mockMvc
        .perform(asyncDispatch(mvcResult))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.status").value(503))
        .andExpect(jsonPath("$.error").value("Service Unavailable"))
        .andExpect(jsonPath("$.message").value("Weather data is currently unavailable"))
        .andExpect(jsonPath("$.path").value("/v1/weather"))
        .andExpect(jsonPath("$.details").isMap());

    verify(weatherService).getWeather("melbourne");
  }
}
