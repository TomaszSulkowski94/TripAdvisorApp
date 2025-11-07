package com.weather.app.weather.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeatherDescriptionsTest {

    @Test
    void getDescription() {
        //given
        //when
        WeatherDescriptions weatherDescriptions = WeatherDescriptions.CLOUDS;
        //then
        assertEquals("Clouds", weatherDescriptions.getDescription());
    }
}