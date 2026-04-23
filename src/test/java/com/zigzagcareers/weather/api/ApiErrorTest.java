package com.zigzagcareers.weather.api;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import java.time.OffsetDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
public class ApiErrorTest {

  @Test
  void shouldExposeRecordValues() {
    OffsetDateTime now = OffsetDateTime.now();
    Map<String, String> details = Map.of("city", "required");

    ApiError error =
        new ApiError(now, 400, "Bad Request", "Validation failed", "/v1/weather", details);

    assertSame(now, error.timestamp());
    assertEquals(400, error.status());
    assertEquals("Bad Request", error.error());
    assertEquals("Validation failed", error.message());
    assertEquals("/v1/weather", error.path());
    assertEquals(details, error.details());
  }
}
