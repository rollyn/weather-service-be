package com.zigzagcareers.weather.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "weather")
public record WeatherProperties(
    @NotBlank String defaultCity,
    @Min(1) long providerTimeoutMillis,
    @Valid ProviderProperties weatherStack,
    @Valid ProviderProperties openWeatherMap) {

  public record ProviderProperties(
      @NotBlank String baseUrl, @NotBlank String apiKey, @NotBlank String path) {}
}
