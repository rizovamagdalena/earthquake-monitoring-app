package com.maggie.assigmentapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class UsgsPropertiesDTO {
    private Double mag;
    private String magType;
    private String place;
    private String title;
    private Long time;
}
