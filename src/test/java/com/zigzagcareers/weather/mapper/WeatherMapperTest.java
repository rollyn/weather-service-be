package com.zigzagcareers.weather.mapper;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import com.zigzagcareers.weather.domain.WeatherData;
import com.zigzagcareers.weather.dto.WeatherResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

@ExtendWith(MockitoExtension.class)
public class WeatherMapperTest {

  private final WeatherMapper mapper = Mappers.getMapper(WeatherMapper.class);

  @Test
  void shouldMapWeatherDataToResponse() {
    WeatherData data = new WeatherData(25, 11);
    WeatherResponse response = mapper.toResponse(data);
    assertEquals(11, response.windSpeed());
    assertEquals(25, response.temperatureDegrees());
  }

  @Test
  void shouldReturnNullWhenSourceIsNull() {
    assertNull(mapper.toResponse(null));
  }
}
