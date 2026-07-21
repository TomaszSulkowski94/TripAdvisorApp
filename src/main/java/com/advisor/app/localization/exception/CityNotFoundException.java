package com.advisor.app.localization.exception;

public class CityNotFoundException extends RuntimeException {
    public CityNotFoundException(Long cityId) {
        super("City not found with id: " + cityId);
    }
}
