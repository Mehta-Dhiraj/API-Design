package com.dhiraj.weatherforecast.full;

import com.dhiraj.weatherforecast.realtime.RealtimeWeatherDTO;

/**
 * Used as a Jackson CUSTOM value filter: a realtime weather object without a status
 * is treated as "empty" and is excluded from the JSON response.
 */
public class RealtimeWeatherFieldFilter {

    @Override
    public boolean equals(Object object) {
        if (object instanceof RealtimeWeatherDTO dto) {
            return dto.getStatus() == null;
        }

        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }
}
