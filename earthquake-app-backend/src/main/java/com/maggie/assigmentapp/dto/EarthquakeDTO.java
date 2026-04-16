package com.maggie.assigmentapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarthquakeDTO {
    private String externalId;

    private Double magnitude;
    private String magType;
    private String place;
    private String title;
    private Long time;
    private Double longitude;
    private Double latitude;
}