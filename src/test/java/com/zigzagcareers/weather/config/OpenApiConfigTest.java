package com.zigzagcareers.weather.config;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
public class OpenApiConfigTest {

  @Test
  void shouldBuildOpenApiInfo() {
    OpenAPI openAPI = new OpenApiConfig().weatherOpenAPI();

    assertEquals("Weather Service API", openAPI.getInfo().getTitle());
    assertEquals("v1", openAPI.getInfo().getVersion());
    assertEquals("API documentation for the weather service", openAPI.getInfo().getDescription());
  }
}
