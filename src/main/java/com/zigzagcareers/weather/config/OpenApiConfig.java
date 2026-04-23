package com.zigzagcareers.weather.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI weatherOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Weather Service API")
                .version("v1")
                .description("API documentation for the weather service"));
  }
}
