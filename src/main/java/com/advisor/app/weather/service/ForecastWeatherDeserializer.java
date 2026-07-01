package com.advisor.app.weather.service;

import com.advisor.app.weather.model.ForecastWeather;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static java.time.ZoneOffset.UTC;

@Service
@NoArgsConstructor
public class ForecastWeatherDeserializer implements Deserializer<List<ForecastWeather>> {

    public static final String LIST = "list";
    public static final String DT = "dt";
    public static final String FEELS_LIKE = "feels_like";
    private static final String MAIN = "main";
    private static final String WEATHER = "weather";
    private static final String DESCRIPTION = "description";
    private static final String TEMP = "temp";
    private static final String TEMP_MIN = "temp_min";
    private static final String TEMP_MAX = "temp_max";
    private static final String HUMIDITY = "humidity";
    private static final String PRESSURE = "pressure";

    @Override
    public List<ForecastWeather> deserialize(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonArray list = root.getAsJsonArray(LIST);

        List<ForecastWeather> result = new ArrayList<>();

        for (JsonElement element : list) {
            JsonObject entry = element.getAsJsonObject();
            JsonObject main = entry.getAsJsonObject(MAIN);
            JsonObject weather = entry.getAsJsonArray(WEATHER).get(0).getAsJsonObject();

            LocalDateTime hour = LocalDateTime.ofEpochSecond(entry.get(DT).getAsLong(), 0, UTC);

            result.add(ForecastWeather.builder()
                    .hour(hour)
                    .temp(main.get(TEMP).getAsDouble())
                    .tempMax(main.get(TEMP_MAX).getAsDouble())
                    .tempMin(main.get(TEMP_MIN).getAsDouble())
                    .feelsLike(main.get(FEELS_LIKE).getAsDouble())
                    .pressure(main.get(PRESSURE).getAsDouble())
                    .humidity(main.get(HUMIDITY).getAsDouble())
                    .mainWeather(weather.get(MAIN).getAsString())
                    .weatherDescription(weather.get(DESCRIPTION).getAsString())
                    .build());
        }

        return result;
    }
}
