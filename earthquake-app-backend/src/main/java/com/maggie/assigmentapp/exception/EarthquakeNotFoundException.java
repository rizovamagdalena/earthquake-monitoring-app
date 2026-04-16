package com.maggie.assigmentapp.exception;

public class EarthquakeNotFoundException extends RuntimeException {
    public EarthquakeNotFoundException(String externalId) {
        super("Earthquake not found with external id: " + externalId);
    }
}

