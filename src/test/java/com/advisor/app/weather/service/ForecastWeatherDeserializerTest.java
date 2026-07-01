package com.advisor.app.weather.service;

import com.advisor.app.weather.model.ForecastWeather;
import com.google.gson.JsonSyntaxException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForecastWeatherDeserializerTest {

    @Test
    void deserializeShouldPass() {
        //given
        String sampleJson = """
                {
                    "cod": "200",
                    "message": 0,
                    "cnt": 2,
                    "list": [
                        {
                            "dt": 1782831600,
                            "main": {
                                "temp": 304.62,
                                "feels_like": 304.85,
                                "temp_min": 304.62,
                                "temp_max": 305.76,
                                "pressure": 1020,
                                "sea_level": 1020,
                                "grnd_level": 1008,
                                "humidity": 41,
                                "temp_kf": -1.14
                            },
                            "weather": [
                                {
                                    "id": 801,
                                    "main": "Clouds",
                                    "description": "few clouds",
                                    "icon": "02d"
                                }
                            ],
                            "clouds": {
                                "all": 15
                            },
                            "wind": {
                                "speed": 3.67,
                                "deg": 33,
                                "gust": 2.35
                            },
                            "visibility": 10000,
                            "pop": 0,
                            "sys": {
                                "pod": "d"
                            },
                            "dt_txt": "2026-06-30 15:00:00"
                        },
                        {
                            "dt": 1782842400,
                            "main": {
                                "temp": 306.2,
                                "feels_like": 308.18,
                                "temp_min": 306.2,
                                "temp_max": 307.28,
                                "pressure": 1019,
                                "sea_level": 1019,
                                "grnd_level": 1007,
                                "humidity": 45,
                                "temp_kf": -1.08
                            },
                            "weather": [
                                {
                                    "id": 802,
                                    "main": "Clouds",
                                    "description": "scattered clouds",
                                    "icon": "03d"
                                }
                            ],
                            "clouds": {
                                "all": 36
                            },
                            "wind": {
                                "speed": 4.45,
                                "deg": 40,
                                "gust": 5.48
                            },
                            "visibility": 10000,
                            "pop": 0,
                            "sys": {
                                "pod": "d"
                            },
                            "dt_txt": "2026-06-30 18:00:00"
                        }
                    ],
                    "city": {
                        "id": 756135,
                        "name": "Warsaw",
                        "coord": {
                            "lat": 52.2298,
                            "lon": 21.0118
                        },
                        "country": "PL",
                        "population": 1000000,
                        "timezone": 7200,
                        "sunrise": 1782785886,
                        "sunset": 1782846046
                    }
                }
                """;
        //when
        List<ForecastWeather> forecast = new ForecastWeatherDeserializer().deserialize(sampleJson);
        //then
        assertEquals(2, forecast.size());

        ForecastWeather first = forecast.get(0);
        assertEquals(LocalDateTime.parse("2026-06-30T15:00:00"), first.getHour());
        assertEquals(304.62, first.getTemp());
        assertEquals(305.76, first.getTempMax());
        assertEquals(304.62, first.getTempMin());
        assertEquals(304.85, first.getFeelsLike());
        assertEquals(1020.0, first.getPressure());
        assertEquals(41.0, first.getHumidity());
        assertEquals("Clouds", first.getMainWeather());
        assertEquals("few clouds", first.getWeatherDescription());

        ForecastWeather second = forecast.get(1);
        assertEquals(LocalDateTime.parse("2026-06-30T18:00:00"), second.getHour());
        assertEquals(306.2, second.getTemp());
        assertEquals(307.28, second.getTempMax());
        assertEquals(306.2, second.getTempMin());
        assertEquals(308.18, second.getFeelsLike());
        assertEquals(1019.0, second.getPressure());
        assertEquals(45.0, second.getHumidity());
        assertEquals("Clouds", second.getMainWeather());
        assertEquals("scattered clouds", second.getWeatherDescription());
    }

    @Test
    void deserializeShouldFailWithMalformedJson() {
        //given
        String incorrectJson = """
                {
                    "cod": "200",
                    "message": 0,
                    "cnt": 1,
                    "list": [
                        {
                            "dt": 1782831600,
                            "main": {
                                "temp": 304.62,
                                "feels_like": 304.85,
                                "temp_min": 304.62,
                                "temp_max": 305.76,
                                "pressure": 1020,
                                "humidity": 41
                            },
                            "weather": {
                                "id": 801,
                                "main": "Clouds",
                                "description": "few clouds",
                                "icon": "02d"
                            },
                            "dt_txt": "2026-06-30 15:00:00"
                        }
                    ],
                    "city": {
                        "id": 756135,
                        "name": "Warsaw"
                    }
                }
                """;
        //when
        assertThrows(ClassCastException.class, () -> new ForecastWeatherDeserializer().deserialize(incorrectJson));
        //then
    }

    @Test
    void deserializeShouldFailWithIncorrectJson() {
        //given
        String incorrectJson = """
               {incorrectJson}
                """;
        //when
        assertThrows(JsonSyntaxException.class, () -> new ForecastWeatherDeserializer().deserialize(incorrectJson));
        //then
    }
}