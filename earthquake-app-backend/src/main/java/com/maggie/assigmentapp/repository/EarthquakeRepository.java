package com.maggie.assigmentapp.repository;

import com.maggie.assigmentapp.model.Earthquake;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EarthquakeRepository extends JpaRepository<Earthquake, Long> {

    Earthquake findByExternalId(String externalId);
}