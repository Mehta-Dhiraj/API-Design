package com.dhiraj.weatherforecast.location;

import com.dhiraj.weatherapicommon.Location;
import com.dhiraj.weatherforecast.AbstractLocationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LocationService extends AbstractLocationService {

    public LocationService(LocationRepository repo) {
        super();
        this.repo = repo;
    }

    public Location save(Location location) {
        return repo.save(location);
    }

    public List<Location> list() {
        return repo.findUnTrashed();
    }

    public Location update(Location locationInRequest) throws LocationNotFoundException {
        String code = locationInRequest.getCode();

        Location locationInDB = repo.findByCode(code);

        if (locationInDB == null) {
            throw new LocationNotFoundException(code);
        }

        locationInDB.copyFieldsFrom(locationInRequest);

        return repo.save(locationInDB);
    }

    public void delete(String code) throws LocationNotFoundException {
        Location location = repo.findByCode(code);

        if (location == null) {
            throw new LocationNotFoundException(code);
        }

        repo.trashByCode(code);
    }
}
