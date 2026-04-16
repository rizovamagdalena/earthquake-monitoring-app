package com.maggie.assigmentapp.client;

import com.maggie.assigmentapp.dto.UsgsResponseDTO;
import com.maggie.assigmentapp.exception.ExternalApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class UsgsApiClient {

    @Value("${usgs.api.url}")
    private String usgsUrl;

    private final RestTemplate restTemplate;

    public UsgsApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public UsgsResponseDTO fetchEarthquakes() {
        try {
            ResponseEntity<UsgsResponseDTO> response =
                    restTemplate.getForEntity(usgsUrl, UsgsResponseDTO.class);
            if (response.getBody() == null) {
                throw new ExternalApiException("USGS API returned empty response");
            }
            return response.getBody();
        } catch (RestClientException e) {
            log.error("Failed to reach USGS API", e);
            throw new ExternalApiException("USGS API unavailable: " + e.getMessage());
        }
    }
}