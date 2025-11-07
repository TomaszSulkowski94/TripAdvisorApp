package com.weather.app.weather.service;

import com.google.gson.JsonSyntaxException;
import com.weather.app.weather.model.CurrentWeather;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CurrentWeatherDeserializerTest {

    @Test
    void deserializeWeatherShouldPass() {
        //given
        String sampleJson = """
                {
                    "coord": {
                        "lon": 21.02,
                        "lat": 52.23
                    },
                    "weather": [
                        {
                            "id": 800,
                            "main": "Clear",
                            "description": "bezchmurnie",
                            "icon": "01n"
                        }
                    ],
                    "base": "stations",
                    "main": {
                        "temp": 7.97,
                        "feels_like": 5.45,
                        "temp_min": 6.48,
                        "temp_max": 9.81,
                        "pressure": 1020,
                        "humidity": 84,
                        "sea_level": 1020,
                        "grnd_level": 1010
                    },
                    "visibility": 10000,
                    "wind": {
                        "speed": 4.12,
                        "deg": 280
                    },
                    "clouds": {
                        "all": 0
                    },
                    "dt": 1760379104,
                    "sys": {
                        "type": 2,
                        "id": 2032856,
                        "country": "PL",
                        "sunrise": 1760331434,
                        "sunset": 1760370404
                    },
                    "timezone": 7200,
                    "id": 756135,
                    "name": "Warszawa",
                    "cod": 200
                }
                """;
        //when
        CurrentWeather currentWeather = new CurrentWeatherDeserializer().deserializeWeather(sampleJson);
        //then
        assertEquals("bezchmurnie", currentWeather.getWeatherDescription());
        assertEquals(9.81, currentWeather.getTempMax());
        assertEquals(6.48, currentWeather.getTempMin());
        assertEquals(7.97, currentWeather.getTemp());
        assertEquals("Warszawa", currentWeather.getStation());
        assertEquals(84.0, currentWeather.getHumidity());
        assertEquals(4.12, currentWeather.getWindSpeed());
        assertEquals(LocalDateTime.parse("2025-10-13T04:57:14"), currentWeather.getSunrise());
        assertEquals(LocalDateTime.parse("2025-10-13T15:46:44"), currentWeather.getSunset());
        assertEquals(1020.0, currentWeather.getPressure());
    }

    @Test
    void deserializeWeatherShouldFailWithMalformedJson() {
        //given
        String incorrectJson = """
                {
                    "coord": {
                        "lon": 21.02,
                        "lat": 52.23
                    },
                    "weather": [
                        {
                            "id": 800,
                            "main": "Clear",
                            "description": "bezchmurnie",
                            "icon": "01n"
                        }
                    ],
                    "base": "stations",
                    "main": {
                        "temp": 7.97,
                        "feels_like": 5.45,
                        "temp_min": 6.48,
                        "temp_max": 9.81,
                        "pressure": 1020,
                        "humidity": 84,
                        "sea_level": 1020,
                        "grnd_level": 1010
                    },
                    "visibility": 10000,
                    "wind": [{
                        "speed": 4.12,
                        "deg": 280}
                    ],
                    "clouds": {
                        "all": 0
                    },
                    "dt": 1760379104,
                    "sys": {
                        "type": 2,
                        "id": 2032856,
                        "country": "PL",
                        "sunrise": 1760331434,
                        "sunset": 1760370404
                    },
                    "timezone": 7200,
                    "id": 756135,
                    "name": "Warszawa",
                    "cod": 200
                }
                """;
        //when
        assertThrows(ClassCastException.class, () -> new CurrentWeatherDeserializer().deserializeWeather(incorrectJson));
        //then
    }

    @Test
    void deserializeWeatherShouldFailWithIncorrectJson() {
        //given
        String incorrectJson = """
               {incorrectJson}
                """;
        //when
        assertThrows(JsonSyntaxException.class, () -> new CurrentWeatherDeserializer().deserializeWeather(incorrectJson));
        //then
    }
}