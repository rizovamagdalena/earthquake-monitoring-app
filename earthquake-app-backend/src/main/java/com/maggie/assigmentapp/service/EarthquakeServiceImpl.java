package com.maggie.assigmentapp.service;

import com.maggie.assigmentapp.client.UsgsApiClient;
import com.maggie.assigmentapp.dto.EarthquakeDTO;
import com.maggie.assigmentapp.dto.UsgsFeatureDTO;
import com.maggie.assigmentapp.dto.UsgsResponseDTO;
import com.maggie.assigmentapp.exception.EarthquakeNotFoundException;
import com.maggie.assigmentapp.model.Earthquake;
import com.maggie.assigmentapp.repository.EarthquakeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class EarthquakeServiceImpl implements EarthquakeService {

    private final EarthquakeRepository repository;
    private final UsgsApiClient apiClient;

    public EarthquakeServiceImpl(EarthquakeRepository repository, UsgsApiClient apiClient) {
        this.repository = repository;
        this.apiClient = apiClient;
    }

    @Override
    public List<EarthquakeDTO> fetchAndStore(Double minMag, Long after) {

        UsgsResponseDTO response = apiClient.fetchEarthquakes();

        List<Earthquake> filtered = response.getFeatures().stream()
                .map(this::toEntity)
                .filter(eq -> eq.getMagnitude() != null && eq.getMagnitude() > minMag)
                .filter(eq -> after == null || (eq.getTime() != null && eq.getTime() > after))
                .toList();

        // delete old data
        repository.deleteAll();

        repository.flush();

        // store only filtered data
        repository.saveAll(filtered);

        log.info("Stored {} earthquakes after filtering (minMag={}, after={})",
                filtered.size(), minMag, after);

        return filtered.stream()
                .map(this::toDTO)
                .toList();
    }
    @Override
    public List<EarthquakeDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

//    @Override
//    public List<EarthquakeDTO> filterByMagnitude(Double minMag) {
//        return repository.findByMagnitudeGreaterThan(minMag)
//                .stream()
//                .map(this::toDTO)
//                .collect(Collectors.toList());
//    }


    @Override
    public void deleteByExternalId(String externalId) {
        Earthquake eq = repository.findByExternalId(externalId);
            if (eq == null) {
                throw new EarthquakeNotFoundException(externalId);
            }
        repository.delete(eq);
    }

    private Earthquake toEntity(UsgsFeatureDTO f) {

        var props = f.getProperties();
        var coords = f.getGeometry().getCoordinates();

        return Earthquake.builder()
                .externalId(f.getId())
                .magnitude(props.getMag())
                .magType(props.getMagType())
                .place(props.getPlace())
                .title(props.getTitle())
                .time(props.getTime())
                .longitude(coords.get(0))
                .latitude(coords.get(1))
                .build();
    }

    private EarthquakeDTO toDTO(Earthquake e) {
        return EarthquakeDTO.builder()
                .externalId(e.getExternalId())
                .magnitude(e.getMagnitude())
                .magType(e.getMagType())
                .place(e.getPlace())
                .title(e.getTitle())
                .time(e.getTime())
                .longitude(e.getLongitude())
                .latitude(e.getLatitude())
                .build();
    }

}