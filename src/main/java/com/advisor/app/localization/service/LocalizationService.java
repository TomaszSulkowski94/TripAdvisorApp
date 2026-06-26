package com.advisor.app.localization.service;

import com.advisor.app.localization.model.City;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.model.CityDto;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public interface LocalizationService {

    City getCity(String cityName, String country);

    List<City> getCities(String cityName, String country, Integer size);

    String getCurrentLocalization(HttpServletRequest httpServletRequest);

    CityEntity saveCityToDB(CityDto cityDto);

    void removeCityFromDb(Long id);

    CityEntity getCityFromDb(Long cityId);

    List<CityDto> getAllCitiesFromDB();
}
