package com.advisor.app.geo.service;

import com.advisor.app.geo.exception.TripException;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.advisor.app.geo.model.TripAdvice;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@NoArgsConstructor
public class TripAdvisorDeserializer {

    private static final String FEATURES = "features";
    private static final String PROPERTIES = "properties";
    private static final String GEOMETRY = "geometry";
    private static final String COORDINATES = "coordinates";
    private static final String NAME = "name";
    private static final String CITY = "city";
    private static final String POSTCODE = "postcode";
    private static final String SUBURB = "suburb";
    private static final String CITY_BLOCK = "city_block";
    private static final String STREET = "street";
    private static final String HOUSE_NUMBER = "housenumber";
    private static final String LON = "lon";
    private static final String LAT = "lat";
    private static final String FORMATTED = "formatted";
    private static final String WEBSITE = "website";
    private static final String CONTACT = "contact";
    private static final String PHONE = "phone";

    public List<TripAdvice> parseResponse(String response) {
        JsonObject root = JsonParser.parseString(response).getAsJsonObject();
        JsonArray features = root.getAsJsonArray(FEATURES);

        List<TripAdvice> results = new ArrayList<>();

        for (JsonElement element : features) {
            JsonObject feature = element.getAsJsonObject();
            JsonObject props = feature.getAsJsonObject(PROPERTIES);
            JsonObject geom = feature.getAsJsonObject(GEOMETRY);

            String phone = null;
            if (props.has(CONTACT) && props.get(CONTACT).isJsonObject()) {
                JsonObject contact = props.getAsJsonObject(CONTACT);
                phone = getString(contact, PHONE);
            }

            double[] coordinates = null;
            if (geom.has(COORDINATES)) {
                JsonArray arr = geom.getAsJsonArray(COORDINATES);
                coordinates = new double[]{arr.get(0).getAsDouble(), arr.get(1).getAsDouble()};
            }

            TripAdvice tripAdvice = TripAdvice.builder()
                    .name(getString(props, NAME))
                    .city(getString(props, CITY))
                    .postCode(getString(props, POSTCODE))
                    .suburb(getString(props, SUBURB))
                    .cityBlock(getString(props, CITY_BLOCK))
                    .street(getString(props, STREET))
                    .houseNumber(getString(props, HOUSE_NUMBER))
                    .longitude(getDouble(props, LON))
                    .latitude(getDouble(props, LAT))
                    .formattedAddress(getString(props, FORMATTED))
                    .phone(phone)
                    .website(getString(props, WEBSITE))
                    .coordinates(coordinates)
                    .build();

            results.add(tripAdvice);
        }

        if (results.isEmpty()) {
            log.warn("Not found any trip advices");
        }

        return results;
    }

    private String getString(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
    }

    private double getDouble(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsDouble() : 0.0;
    }
}
