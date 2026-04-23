package com.zigzagcareers.weather.provider;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.zigzagcareers.weather.config.WeatherProperties;
import com.zigzagcareers.weather.domain.WeatherData;
import com.zigzagcareers.weather.exception.ProviderUnavailableException;
import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

@ExtendWith(MockitoExtension.class)
public class OpenWeatherProviderTest {

  @SuppressWarnings({"rawtypes", "unchecked"})
  @Test
  void shouldReturnWeatherDataWhenRestCallSucceeds() throws Exception {
    OpenWeatherProvider provider = new OpenWeatherProvider(properties());
    RestClient client = mock(RestClient.class);
    RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
    RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
    RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);
    ReflectionTestUtils.setField(provider, "client", client);

    when(client.get()).thenReturn(uriSpec);
    when(uriSpec.uri(any(Function.class)))
        .thenAnswer(
            invocation -> {
              Function<UriBuilder, URI> uriFunction = invocation.getArgument(0);
              UriBuilder uriBuilder = mock(UriBuilder.class);
              when(uriBuilder.path(any(String.class))).thenReturn(uriBuilder);
              when(uriBuilder.queryParam(any(String.class), any(Object[].class)))
                  .thenReturn(uriBuilder);
              when(uriBuilder.build()).thenReturn(URI.create("http://example.com"));
              uriFunction.apply(uriBuilder);
              return headersSpec;
            });
    when(headersSpec.retrieve()).thenReturn(responseSpec);
    when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);

    Object response = openWeatherResponse(20.7, 5.5);
    when(responseSpec.body(any(Class.class))).thenReturn(response);

    WeatherData data = provider.fetch("melbourne");

    assertEquals(20, data.temperatureDegrees());
    assertEquals(19, data.windSpeed());
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  @Test
  void shouldWrapExceptionWhenRestCallFails() {
    OpenWeatherProvider provider = new OpenWeatherProvider(properties());
    RestClient client = mock(RestClient.class);
    RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
    RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
    RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);
    ReflectionTestUtils.setField(provider, "client", client);

    when(client.get()).thenReturn(uriSpec);
    when(uriSpec.uri(any(Function.class))).thenReturn(headersSpec);
    when(headersSpec.retrieve()).thenReturn(responseSpec);
    when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
    RuntimeException root = new RuntimeException("boom");
    when(responseSpec.body(any(Class.class))).thenThrow(root);

    ProviderUnavailableException ex =
        assertThrows(ProviderUnavailableException.class, () -> provider.fetch("melbourne"));

    assertEquals("OpenWeather failed", ex.getMessage());
    assertSame(root, ex.getCause());
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  @Test
  void shouldWrapProviderErrorFromOnStatusHandler() throws Exception {
    OpenWeatherProvider provider = new OpenWeatherProvider(properties());
    RestClient client = mock(RestClient.class);
    RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
    RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
    RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);
    ReflectionTestUtils.setField(provider, "client", client);

    when(client.get()).thenReturn(uriSpec);
    when(uriSpec.uri(any(Function.class))).thenReturn(headersSpec);
    when(headersSpec.retrieve()).thenReturn(responseSpec);
    when(responseSpec.onStatus(any(), any()))
        .thenAnswer(
            invocation -> {
              RestClient.ResponseSpec.ErrorHandler errorHandler = invocation.getArgument(1);
              errorHandler.handle(null, null);
              return responseSpec;
            });

    ProviderUnavailableException ex =
        assertThrows(ProviderUnavailableException.class, () -> provider.fetch("melbourne"));

    assertEquals("OpenWeather failed", ex.getMessage());
    assertEquals("OpenWeather error", ex.getCause().getMessage());
  }

  private WeatherProperties properties() {
    return new WeatherProperties(
        "melbourne",
        500,
        new WeatherProperties.ProviderProperties("stack.example.com", "stack-key", "/current"),
        new WeatherProperties.ProviderProperties("open.example.com", "open-key", "/weather"));
  }

  private Object openWeatherResponse(double temp, double windSpeed) throws Exception {
    Class<?> mainClass =
        Class.forName("com.zigzagcareers.weather.provider.OpenWeatherProvider$Main");
    Constructor<?> mainCtor = mainClass.getDeclaredConstructor(Double.class);
    mainCtor.setAccessible(true);
    Object main = mainCtor.newInstance(temp);

    Class<?> windClass =
        Class.forName("com.zigzagcareers.weather.provider.OpenWeatherProvider$Wind");
    Constructor<?> windCtor = windClass.getDeclaredConstructor(Double.class);
    windCtor.setAccessible(true);
    Object wind = windCtor.newInstance(windSpeed);

    Class<?> responseClass =
        Class.forName("com.zigzagcareers.weather.provider.OpenWeatherProvider$Response");
    Constructor<?> responseCtor = responseClass.getDeclaredConstructor(mainClass, windClass);
    responseCtor.setAccessible(true);
    return responseCtor.newInstance(main, wind);
  }
}
