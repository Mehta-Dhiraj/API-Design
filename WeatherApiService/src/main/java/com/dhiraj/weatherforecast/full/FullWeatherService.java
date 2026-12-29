package com.dhiraj.weatherforecast.full;

import com.dhiraj.weatherapicommon.DailyWeather;
import com.dhiraj.weatherapicommon.HourlyWeather;
import com.dhiraj.weatherapicommon.Location;
import com.dhiraj.weatherapicommon.RealtimeWeather;
import com.dhiraj.weatherforecast.AbstractLocationService;
import com.dhiraj.weatherforecast.location.LocationNotFoundException;
import com.dhiraj.weatherforecast.location.LocationRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class FullWeatherService extends AbstractLocationService {

    public FullWeatherService(LocationRepository repo) {
        super();
        this.repo = repo;
    }

    public Location getByLocation(Location locationFromIP) {
        String cityName = locationFromIP.getCityName();
        String countryCode = locationFromIP.getCountryCode();

        Location locationInDB = repo.findByCountryCodeAndCityName(countryCode, cityName);

        if (locationInDB == null) {
            throw new LocationNotFoundException(countryCode, cityName);
        }

        return locationInDB;
    }

    public Location update(String locationCode, Location locationInRequest) {
        Location locationInDB = get(locationCode);

        setLocationForWeatherData(locationInRequest, locationInDB);

        saveRealtimeWeatherIfNotExistBefore(locationInRequest, locationInDB);

        locationInRequest.copyAllFieldsFrom(locationInDB);

        return repo.save(locationInRequest);
    }

    private void saveRealtimeWeatherIfNotExistBefore(Location locationInRequest, Location locationInDB) {
        if (locationInDB.getRealtimeWeather() == null) {
            locationInDB.setRealtimeWeather(locationInRequest.getRealtimeWeather());
            repo.save(locationInDB);
        }
    }

    private void setLocationForWeatherData(Location locationInRequest, Location locationInDB) {
        RealtimeWeather realtimeWeather = locationInRequest.getRealtimeWeather();
        realtimeWeather.setLocation(locationInDB);
        realtimeWeather.setLastUpdated(new Date());

        List<DailyWeather> listDailyWeather = locationInRequest.getListDailyWeather();
        listDailyWeather.forEach(dw -> dw.getId().setLocation(locationInDB));

        List<HourlyWeather> hourlyWeatherList = locationInRequest.getHourlyWeatherList();
        hourlyWeatherList.forEach(hw -> hw.getId().setLocation(locationInDB));
    }
}
