package com.maggie.assigmentapp.controller;

import com.maggie.assigmentapp.dto.EarthquakeDTO;
import com.maggie.assigmentapp.service.EarthquakeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/earthquakes")
public class EarthquakeController {


    private final EarthquakeService earthquakeService;

    public EarthquakeController(EarthquakeService earthquakeService) {
        this.earthquakeService = earthquakeService;
    }

    @PostMapping("/fetch")
    public ResponseEntity<List<EarthquakeDTO>> fetchAndStore(
            @RequestParam(required = false, defaultValue = "2.0") Double minMag,
            @RequestParam(required = false) Long after
    ) {
        try {
            List<EarthquakeDTO> result = earthquakeService.fetchAndStore(minMag, after);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.emptyList());
        }
    }

    @GetMapping
    public ResponseEntity<List<EarthquakeDTO>> getAll() {
        return ResponseEntity.ok(earthquakeService.getAll());
    }


    @DeleteMapping("/{externalId}")
    public ResponseEntity<Void> delete(@PathVariable String externalId) {
        earthquakeService.deleteByExternalId(externalId);
        return ResponseEntity.noContent().build();
    }
}