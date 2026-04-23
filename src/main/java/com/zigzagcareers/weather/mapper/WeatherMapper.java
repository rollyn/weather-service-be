package com.zigzagcareers.weather.mapper;

import com.zigzagcareers.weather.domain.WeatherData;
import com.zigzagcareers.weather.dto.WeatherResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WeatherMapper {

    WeatherResponse toResponse(WeatherData weatherData);
}
