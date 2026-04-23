package com.zigzagcareers.weather.provider;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zigzagcareers.weather.config.WeatherProperties;
import com.zigzagcareers.weather.domain.WeatherData;
import com.zigzagcareers.weather.exception.ProviderUnavailableException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Order(1)
public class WeatherStackProvider implements WeatherProvider {

  private final RestClient client;
  private final WeatherProperties props;

  public WeatherStackProvider(WeatherProperties props) {
    this.props = props;
    this.client = RestClient.builder()
            .baseUrl("http://" + props.weatherStack().baseUrl())
            .build();
  }

  @Override
  public WeatherData fetch(String city) {
    try {
      Response r = client.get()
              .uri(u -> u.path(props.weatherStack().path())
                      .queryParam("access_key", props.weatherStack().apiKey())
                      .queryParam("query", city)
                      .build())
              .retrieve()
              .onStatus(HttpStatusCode::isError, (req, res) -> {
                throw new ProviderUnavailableException("WeatherStack error");
              })
              .body(Response.class);

      return new WeatherData(
              r.current.temperature,
              r.current.windSpeed
      );

    } catch (Exception ex) {
      throw new ProviderUnavailableException("WeatherStack failed", ex);
    }
  }

  private record Response(Current current) {}

  private record Current(
          Integer temperature,
          @JsonProperty("wind_speed")
          Integer windSpeed
  ) {}
}
