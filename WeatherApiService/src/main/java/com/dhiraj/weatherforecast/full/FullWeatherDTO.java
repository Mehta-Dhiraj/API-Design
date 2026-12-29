package com.dhiraj.weatherforecast.full;

import com.dhiraj.weatherforecast.daily.DailyWeatherDTO;
import com.dhiraj.weatherforecast.hourly.HourlyWeatherDTO;
import com.dhiraj.weatherforecast.realtime.RealtimeWeatherDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class FullWeatherDTO {

    private String location;

    @JsonProperty("realtime_weather")
    @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = RealtimeWeatherFieldFilter.class)
    @Valid
    private RealtimeWeatherDTO realtimeWeather = new RealtimeWeatherDTO();

    // field names match the Location entity so ModelMapper can map them with the STRICT strategy
    @JsonProperty("hourly_forecast")
    @Valid
    private List<HourlyWeatherDTO> hourlyWeatherList = new ArrayList<>();

    @JsonProperty("daily_forecast")
    @Valid
    private List<DailyWeatherDTO> listDailyWeather = new ArrayList<>();
}
