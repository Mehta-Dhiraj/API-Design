package com.dhiraj.weatherforecast.full;

import com.dhiraj.weatherapicommon.Location;
import com.dhiraj.weatherforecast.BadRequestException;
import com.dhiraj.weatherforecast.CommonUtility;
import com.dhiraj.weatherforecast.realtime.GeolocationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/full")
public class FullWeatherApiController {

    private final GeolocationService locationService;
    private final FullWeatherService weatherService;
    private final ModelMapper modelMapper;

    public FullWeatherApiController(GeolocationService locationService, FullWeatherService weatherService,
                                    ModelMapper modelMapper) {
        this.locationService = locationService;
        this.weatherService = weatherService;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<?> getFullWeatherByIPAddress(HttpServletRequest request) {
        String ipAddress = CommonUtility.getIPAddress(request);

        Location locationFromIP = locationService.getLocation(ipAddress);
        Location locationInDB = weatherService.getByLocation(locationFromIP);

        return ResponseEntity.ok(entity2DTO(locationInDB));
    }

    @GetMapping("/{locationCode}")
    public ResponseEntity<?> getFullWeatherByLocationCode(@PathVariable String locationCode) {
        Location locationInDB = weatherService.get(locationCode);

        return ResponseEntity.ok(entity2DTO(locationInDB));
    }

    @PutMapping("/{locationCode}")
    public ResponseEntity<?> updateFullWeather(@PathVariable String locationCode,
                                               @RequestBody @Valid FullWeatherDTO dto) throws BadRequestException {

        if (dto.getHourlyWeatherList().isEmpty()) {
            throw new BadRequestException("Hourly weather data cannot be empty");
        }

        if (dto.getListDailyWeather().isEmpty()) {
            throw new BadRequestException("Daily weather data cannot be empty");
        }

        Location locationInRequest = dto2Entity(dto);

        Location updatedLocation = weatherService.update(locationCode, locationInRequest);

        return ResponseEntity.ok(entity2DTO(updatedLocation));
    }

    private FullWeatherDTO entity2DTO(Location entity) {
        FullWeatherDTO dto = modelMapper.map(entity, FullWeatherDTO.class);

        // do not show the field location in realtime_weather object
        dto.getRealtimeWeather().setLocation(null);
        return dto;
    }

    private Location dto2Entity(FullWeatherDTO dto) {
        return modelMapper.map(dto, Location.class);
    }
}
