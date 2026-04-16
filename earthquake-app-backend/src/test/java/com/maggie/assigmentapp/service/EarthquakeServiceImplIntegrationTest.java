package com.maggie.assigmentapp.service;

import com.maggie.assigmentapp.client.UsgsApiClient;
import com.maggie.assigmentapp.dto.*;
import com.maggie.assigmentapp.exception.EarthquakeNotFoundException;
import com.maggie.assigmentapp.model.Earthquake;
import com.maggie.assigmentapp.repository.EarthquakeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EarthquakeServiceTest {

    @Mock
    private EarthquakeRepository repository;

    @Mock
    private UsgsApiClient apiClient;

    @InjectMocks
    private EarthquakeServiceImpl service;

    private UsgsResponseDTO mockResponse;

    @BeforeEach
    void setUp() {
        mockResponse = createMockResponse();
    }

    // ================= FETCH & STORE ================= //

    @Test
    void fetchAndStore_filtersAndSavesCorrectly() {
        when(apiClient.fetchEarthquakes()).thenReturn(mockResponse);
        when(repository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<EarthquakeDTO> result = service.fetchAndStore(2.0, null);

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getMagnitude()).isGreaterThan(2.0);

        verify(apiClient, times(1)).fetchEarthquakes();
        verify(repository, times(1)).deleteAll();
        verify(repository, times(1)).flush();
        verify(repository, times(1)).saveAll(anyList());
    }

    @Test
    void fetchAndStore_filtersByMinMagnitude() {
        when(apiClient.fetchEarthquakes()).thenReturn(mockResponse);

        List<EarthquakeDTO> result = service.fetchAndStore(6.0, null);

        assertThat(result).isEmpty();
        verify(repository).saveAll(List.of());
    }

    @Test
    void fetchAndStore_filtersByTime() {
        when(apiClient.fetchEarthquakes()).thenReturn(mockResponse);

        List<EarthquakeDTO> result = service.fetchAndStore(2.0, 2000L);

        assertThat(result).isEmpty();
    }

    @Test
    void fetchAndStore_whenAfterIsNull_doesNotFilterByTime() {
        when(apiClient.fetchEarthquakes()).thenReturn(mockResponse);

        List<EarthquakeDTO> result = service.fetchAndStore(2.0, null);

        assertThat(result).hasSize(1);
    }

    @Test
    void fetchAndStore_handlesNullMagnitude() {
        mockResponse.getFeatures().get(0).getProperties().setMag(null);
        when(apiClient.fetchEarthquakes()).thenReturn(mockResponse);

        List<EarthquakeDTO> result = service.fetchAndStore(2.0, null);

        assertThat(result).isEmpty();
    }

    @Test
    void fetchAndStore_handlesEmptyResponse() {
        mockResponse.setFeatures(List.of());
        when(apiClient.fetchEarthquakes()).thenReturn(mockResponse);

        List<EarthquakeDTO> result = service.fetchAndStore(2.0, null);

        assertThat(result).isEmpty();
        verify(repository).deleteAll();
        verify(repository).saveAll(List.of());
    }

    @Test
    void fetchAndStore_executesOperationsInCorrectOrder() {
        when(apiClient.fetchEarthquakes()).thenReturn(mockResponse);
        when(repository.saveAll(anyList())).thenReturn(List.of());

        service.fetchAndStore(2.0, null);

        InOrder inOrder = inOrder(repository);
        inOrder.verify(repository).deleteAll();
        inOrder.verify(repository).flush();
        inOrder.verify(repository).saveAll(anyList());
    }

    // ================= GET ALL ================= //

    @Test
    void getAll_returnsMappedData() {
        when(repository.findAll()).thenReturn(List.of(createEntity("eq1", 5.0)));

        List<EarthquakeDTO> result = service.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getExternalId()).isEqualTo("eq1");
    }

    // ================= DELETE ================= //

    @Test
    void deleteByExternalId_removesItem() {
        Earthquake eq = createEntity("eq1", 5.0);
        when(repository.findByExternalId("eq1")).thenReturn(eq);

        service.deleteByExternalId("eq1");

        verify(repository).delete(eq);
    }

    @Test
    void deleteByExternalId_throwsIfNotFound() {
        when(repository.findByExternalId("missing")).thenReturn(null);

        assertThatThrownBy(() ->
                service.deleteByExternalId("missing"))
                .isInstanceOf(EarthquakeNotFoundException.class);
    }

    // ================= HELPERS ================= //

    private UsgsResponseDTO createMockResponse() {
        UsgsFeatureDTO feature = new UsgsFeatureDTO();
        feature.setId("eq1");

        UsgsPropertiesDTO props = new UsgsPropertiesDTO();
        props.setMag(5.5);
        props.setMagType("ml");
        props.setPlace("Test place");
        props.setTitle("Test earthquake");
        props.setTime(1000L);

        feature.setProperties(props);

        UsgsGeometryDTO geometry = new UsgsGeometryDTO();
        geometry.setCoordinates(List.of(10.0, 20.0, 5.0));

        feature.setGeometry(geometry);

        UsgsResponseDTO response = new UsgsResponseDTO();
        response.setFeatures(List.of(feature));

        return response;
    }

    private Earthquake createEntity(String id, Double mag) {
        return Earthquake.builder()
                .externalId(id)
                .magnitude(mag)
                .magType("ml")
                .place("place")
                .title("title")
                .time(1000L)
                .longitude(10.0)
                .latitude(20.0)
                .build();
    }
}