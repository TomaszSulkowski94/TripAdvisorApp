package com.advisor.app.localization.service;

import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.model.CityRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class LocalizationDbServiceImpl implements LocalizationDbService {

    private final CityRepository cityRepository;

    @Autowired
    public LocalizationDbServiceImpl(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    @Override
    public CityEntity saveCityToDB(CityDto cityDto) {
        log.info("Saving city to Database");
        return cityRepository.save(cityDto.mapToEntity());
    }

    @Override
    public void removeCityFromDb(Long cityId) {
        log.info("Removing city from DB");
        cityRepository.delete(getCityFromDb(cityId));
    }

    @Override
    public CityEntity getCityFromDb(Long cityId) {
        Optional<CityEntity> city = cityRepository.findById(cityId);
        if (city.isEmpty()) {
            throw new EntityNotFoundException("Not found city with id {%d}".formatted(cityId));
        }
        return city.get();
    }

    @Override
    public List<CityDto> getAllCitiesFromDB() {
        return cityRepository.findAll().stream().map(CityEntity::mapToCityDTO).toList();
    }

}
