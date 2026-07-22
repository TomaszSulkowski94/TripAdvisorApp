package com.advisor.app.localization.service;

import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;

import java.util.List;

public interface LocalizationDbService {

    CityEntity saveCityToDB(CityDto cityDto);

    void removeCityFromDb(Long id);

    CityEntity getCityFromDb(Long cityId);

    List<CityDto> getAllCitiesFromDB();
}
