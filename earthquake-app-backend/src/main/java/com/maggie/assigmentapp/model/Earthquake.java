package com.maggie.assigmentapp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "earthquakes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Earthquake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String externalId;

    private Double magnitude;
    private String magType;
    private String place;
    private String title;
    private Long time;

    private Double longitude;
    private Double latitude;
}