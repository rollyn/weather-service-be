package com.zigzagcareers.weather.api;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.zigzagcareers.weather.exception.ProviderUnavailableException;
import com.zigzagcareers.weather.exception.WeatherUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

@ExtendWith(MockitoExtension.class)
public class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  void shouldHandleWeatherUnavailable() {
    ApiError body =
        handler
            .handleWeatherUnavailable(
                new WeatherUnavailableException("down"), request("/v1/weather"))
            .getBody();

    assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), body.status());
    assertEquals("down", body.message());
  }

  @Test
  void shouldHandleProviderUnavailable() {
    ApiError body =
        handler
            .handleProviderUnavailable(
                new ProviderUnavailableException("provider down"), request("/v1/weather"))
            .getBody();

    assertEquals(HttpStatus.BAD_GATEWAY.value(), body.status());
    assertEquals("Weather provider is currently unavailable", body.message());
  }

  @Test
  void shouldHandleIllegalArgument() {
    ApiError body =
        handler
            .handleIllegalArgument(new IllegalArgumentException("bad city"), request("/v1/weather"))
            .getBody();

    assertEquals(HttpStatus.BAD_REQUEST.value(), body.status());
    assertEquals("bad city", body.message());
  }

  @Test
  void shouldHandleMethodArgumentNotValid() {
    BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "request");
    result.addError(new FieldError("request", "city", "City must not be blank"));
    MethodArgumentNotValidException ex =
        new MethodArgumentNotValidException(mock(MethodParameter.class), result);

    ApiError body = handler.handleMethodArgumentNotValid(ex, request("/v1/weather")).getBody();

    assertEquals(HttpStatus.BAD_REQUEST.value(), body.status());
    assertEquals("Validation failed", body.message());
    assertEquals("City must not be blank", body.details().get("city"));
  }

  @Test
  void shouldHandleConstraintViolation() {
    @SuppressWarnings("unchecked")
    ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
    Path path = mock(Path.class);
    when(path.toString()).thenReturn("city");
    when(violation.getPropertyPath()).thenReturn(path);
    when(violation.getMessage()).thenReturn("must match pattern");

    ApiError body =
        handler
            .handleConstraintViolation(
                new ConstraintViolationException(Set.of(violation)), request("/v1/weather"))
            .getBody();

    assertEquals(HttpStatus.BAD_REQUEST.value(), body.status());
    assertEquals("Validation failed", body.message());
    assertEquals("must match pattern", body.details().get("city"));
  }

  @Test
  void shouldHandleUnexpectedException() {
    ApiError body =
        handler.handleUnexpected(new RuntimeException("boom"), request("/v1/weather")).getBody();

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), body.status());
    assertEquals("An unexpected error occurred", body.message());
    assertTrue(body.details().isEmpty());
  }

  private HttpServletRequest request(String uri) {
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn(uri);
    return request;
  }
}
