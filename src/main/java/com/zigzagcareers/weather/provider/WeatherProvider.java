package com.zigzagcareers.weather.provider;

import com.zigzagcareers.weather.domain.WeatherData;

public interface WeatherProvider {
    WeatherData fetch(String city);
}
