package com.advisor.app.weather.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.advisor.app.weather.model.CurrentWeather;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static java.time.ZoneOffset.UTC;

@Service
@NoArgsConstructor
public class CurrentWeatherDeserializer implements Deserializer<CurrentWeather> {

    private static final String MAIN = "main";
    private static final String SYS = "sys";
    private static final String WEATHER = "weather";
    private static final String WIND = "wind";
    private static final String SUNSET = "sunset";
    private static final String SUNRISE = "sunrise";
    private static final String DESCRIPTION = "description";
    private static final String TEMP = "temp";
    private static final String TEMP_MIN = "temp_min";
    private static final String TEMP_MAX = "temp_max";
    private static final String HUMIDITY = "humidity";
    private static final String PRESSURE = "pressure";
    private static final String NAME = "name";
    private static final String SPEED = "speed";

    @Override
    public CurrentWeather deserialize(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        LocalDateTime sunsetTime = LocalDateTime.ofEpochSecond(root.getAsJsonObject(SYS).getAsJsonObject().get(SUNSET).getAsLong(), 0, UTC);
        LocalDateTime sunriseTime = LocalDateTime.ofEpochSecond(root.getAsJsonObject(SYS).getAsJsonObject().get(SUNRISE).getAsLong(), 0, UTC);

        return CurrentWeather.builder()
                .weatherDescription(root.getAsJsonArray(WEATHER).get(0).getAsJsonObject().get(DESCRIPTION).getAsString())
                .mainWeather(root.getAsJsonArray(WEATHER).get(0).getAsJsonObject().get(MAIN).getAsString())
                .temp(root.getAsJsonObject(MAIN).getAsJsonObject().get(TEMP).getAsDouble())
                .tempMin(root.getAsJsonObject(MAIN).getAsJsonObject().get(TEMP_MIN).getAsDouble())
                .tempMax(root.getAsJsonObject(MAIN).getAsJsonObject().get(TEMP_MAX).getAsDouble())
                .humidity(root.getAsJsonObject(MAIN).getAsJsonObject().get(HUMIDITY).getAsDouble())
                .pressure(root.getAsJsonObject(MAIN).getAsJsonObject().get(PRESSURE).getAsDouble())
                .station(root.get(NAME).getAsString())
                .windSpeed(root.getAsJsonObject(WIND).getAsJsonObject().get(SPEED).getAsDouble())
                .sunrise(sunriseTime)
                .sunset(sunsetTime)
                .build();
    }
}
