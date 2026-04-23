package com.zigzagcareers.weather.controller;

import com.zigzagcareers.weather.dto.WeatherResponse;
import com.zigzagcareers.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/v1/weather")
@Validated
@Tag(name = "Weather API", description = "Weather service endpoints")
public class WeatherController {

  private final WeatherService weatherService;

  public WeatherController(WeatherService weatherService) {
    this.weatherService = weatherService;
  }

  @GetMapping
  @Operation(
      summary = "Get weather by city",
      description =
          "Fetch weather data for any city. Falls back to cached data if providers are unavailable.")
  public CompletableFuture<WeatherResponse> getWeather(
      @Parameter(description = "City name", example = "melbourne")
          @RequestParam(defaultValue = "melbourne")
          @NotBlank(message = "City must not be blank")
          @Size(max = 100, message = "City name is too long")
          String city) {
    return weatherService.getWeather(city);
  }
}
