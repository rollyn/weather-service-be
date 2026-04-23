package com.zigzagcareers.weather.service;

import com.zigzagcareers.weather.domain.WeatherData;
import com.zigzagcareers.weather.exception.ProviderUnavailableException;
import com.zigzagcareers.weather.provider.WeatherProvider;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class WeatherProviderExecutor {

  private final List<WeatherProvider> providers;

  public WeatherProviderExecutor(List<WeatherProvider> providers) {
    this.providers = providers;
  }

  public WeatherData fetch(String city) {
    ProviderUnavailableException lastException = null;

    for (WeatherProvider provider : providers) {
      try {
        return provider.fetch(city);
      } catch (ProviderUnavailableException ex) {
        lastException = ex;
      }
    }

    throw lastException != null
        ? lastException
        : new ProviderUnavailableException("No weather provider available");
  }
}
