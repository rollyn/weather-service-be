package com.zigzagcareers.weather.exception;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
public class ProviderUnavailableExceptionTest {

  @Test
  void shouldCreateWithMessage() {
    ProviderUnavailableException ex = new ProviderUnavailableException("failed");
    assertEquals("failed", ex.getMessage());
  }

  @Test
  void shouldCreateWithMessageAndCause() {
    RuntimeException cause = new RuntimeException("root");
    ProviderUnavailableException ex = new ProviderUnavailableException("failed", cause);

    assertEquals("failed", ex.getMessage());
    assertSame(cause, ex.getCause());
  }
}
