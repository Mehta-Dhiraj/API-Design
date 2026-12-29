package com.dhiraj.weatherforecast;

import com.dhiraj.weatherapicommon.DailyWeather;
import com.dhiraj.weatherapicommon.HourlyWeather;
import com.dhiraj.weatherapicommon.Location;
import com.dhiraj.weatherapicommon.RealtimeWeather;
import com.dhiraj.weatherforecast.daily.DailyWeatherDTO;
import com.dhiraj.weatherforecast.full.FullWeatherDTO;
import com.dhiraj.weatherforecast.hourly.HourlyWeatherDTO;
import com.dhiraj.weatherforecast.realtime.RealtimeWeatherDTO;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EntityScan(basePackages = {"com.dhiraj.weatherapiservice", "com.dhiraj.weatherapicommon"})
public class WeatherApiServiceApplication {

    @Bean
    public ModelMapper getModelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);

        configureMappingForHourlyWeather(mapper);

        configureMappingForDailyWeather(mapper);

        configureMappingForFullWeather(mapper);

        configureMappingForRealtimeWeather(mapper);

        return mapper;
    }

    private void configureMappingForRealtimeWeather(ModelMapper mapper) {
        mapper.typeMap(RealtimeWeatherDTO.class, RealtimeWeather.class)
                .addMappings(m -> m.skip(RealtimeWeather::setLocation));
    }

    private void configureMappingForFullWeather(ModelMapper mapper) {
        mapper.typeMap(Location.class, FullWeatherDTO.class)
                .addMapping(Location::toString, FullWeatherDTO::setLocation);
    }

    private void configureMappingForDailyWeather(ModelMapper mapper) {
        mapper.typeMap(DailyWeather.class, DailyWeatherDTO.class)
                .addMapping(src -> src.getId().getDayOfMonth(), DailyWeatherDTO::setDayOfMonth)
                .addMapping(src -> src.getId().getMonth(), DailyWeatherDTO::setMonth);

        mapper.typeMap(DailyWeatherDTO.class, DailyWeather.class)
                .addMapping(DailyWeatherDTO::getDayOfMonth,
                        (dest, value) -> dest.getId().setDayOfMonth(value != null ? (int) value : 0))
                .addMapping(DailyWeatherDTO::getMonth,
                        (dest, value) -> dest.getId().setMonth(value != null ? (int) value : 0));
    }

    private void configureMappingForHourlyWeather(ModelMapper mapper) {
        mapper.typeMap(HourlyWeather.class, HourlyWeatherDTO.class)
                .addMapping(src -> src.getId().getHourOfDay(), HourlyWeatherDTO::setHourOfDay);

        mapper.typeMap(HourlyWeatherDTO.class, HourlyWeather.class)
                .addMapping(HourlyWeatherDTO::getHourOfDay,
                        (dest, value) -> dest.getId().setHourOfDay(value != null ? (int) value : 0));
    }

    public static void main(String[] args) {
        SpringApplication.run(WeatherApiServiceApplication.class, args);
    }

}
