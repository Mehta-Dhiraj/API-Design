package com.dhiraj.weatherforecast;

import com.dhiraj.weatherapicommon.Location;
import com.dhiraj.weatherforecast.location.LocationNotFoundException;
import com.dhiraj.weatherforecast.location.LocationRepository;

public abstract class AbstractLocationService {

    protected LocationRepository repo;

    public Location get(String code) {
        Location location = repo.findByCode(code);

        if (location == null) {
            throw new LocationNotFoundException(code);
        }

        return location;
    }
}
