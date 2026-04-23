package com.zigzagcareers.weather.provider;

import com.zigzagcareers.weather.config.WeatherProperties;
import com.zigzagcareers.weather.domain.WeatherData;
import com.zigzagcareers.weather.exception.ProviderUnavailableException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Order(2)
public class OpenWeatherProvider implements WeatherProvider {

  private static final double MPS_TO_KPH = 3.6;
  private static final String COUNTRY_CODE = "AU";

  private final RestClient client;
  private final WeatherProperties props;

  public OpenWeatherProvider(WeatherProperties props) {
    this.props = props;
    this.client = RestClient.builder()
            .baseUrl("http://" + props.openWeatherMap().baseUrl())
            .build();
  }

  @Override
  public WeatherData fetch(String city) {
    try {
      Response r = client.get()
              .uri(u -> u.path(props.openWeatherMap().path())
                      .queryParam("q", city + "," + COUNTRY_CODE)
                      .queryParam("units", "metric")
                      .queryParam("appid", props.openWeatherMap().apiKey())
                      .build())
              .retrieve()
              .onStatus(HttpStatusCode::isError, (req, res) -> {
                throw new ProviderUnavailableException("OpenWeather error");
              })
              .body(Response.class);

      return new WeatherData(
              r.main.temp.intValue(),
              (int) (r.wind.speed * MPS_TO_KPH)
      );

    } catch (Exception ex) {
      throw new ProviderUnavailableException("OpenWeather failed", ex);
    }
  }

  private record Response(Main main, Wind wind) {}
  private record Main(Double temp) {}
  private record Wind(Double speed) {}
}
