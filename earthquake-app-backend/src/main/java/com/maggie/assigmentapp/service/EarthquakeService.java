package com.maggie.assigmentapp.service;

import com.maggie.assigmentapp.dto.EarthquakeDTO;

import java.util.List;

public interface EarthquakeService {
    List<EarthquakeDTO> fetchAndStore(Double minMag, Long after);
    List<EarthquakeDTO> getAll();
//    List<EarthquakeDTO> filterByMagnitude(Double minMag);
    void deleteByExternalId(String externalId);
}