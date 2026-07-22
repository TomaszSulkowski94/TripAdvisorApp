package com.advisor.app.localization.service;

import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.model.CityRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalizationDbServiceImplTest {

    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private LocalizationDbServiceImpl localizationDbService;

    @Test
    void saveCityToDbShouldReturnPass() {
        //given
        CityDto cityDto = CityDto.builder()
                .name("Katowice")
                .latitude(50.2597)
                .longitude(19.0217)
                .timezone("Europe/Warsaw")
                .country("Polska")
                .countryCode("PL")
                .district("Śląskie")
                .build();

        CityEntity savedEntity = CityEntity.builder()
                .id(1L)
                .name("Katowice")
                .latitude(50.2597)
                .longitude(19.0217)
                .timezone("Europe/Warsaw")
                .country("Polska")
                .countryCode("PL")
                .district("Śląskie")
                .build();

        when(cityRepository.save(any(CityEntity.class))).thenReturn(savedEntity);
        //when
        CityEntity result = localizationDbService.saveCityToDB(cityDto);
        //then
        assertEquals(savedEntity, result);
        verify(cityRepository).save(any(CityEntity.class));
    }

    @Test
    void saveCityToDbShouldPassEntityWithNullIdToRepository() {
        //given
        CityDto cityDto = CityDto.builder()
                .id(99L)
                .name("Wrocław")
                .latitude(51.1079)
                .longitude(17.0385)
                .build();
        when(cityRepository.save(any(CityEntity.class))).thenReturn(cityDto.mapToEntity());
        //when
        localizationDbService.saveCityToDB(cityDto);
        //then
        verify(cityRepository, times(1)).save(any());
    }

    @Test
    void getCityFromDbShouldReturnEntityWhenFound() {
        //given
        CityEntity city = CityEntity.builder()
                .id(1L)
                .name("Katowice")
                .build();
        when(cityRepository.findById(1L)).thenReturn(Optional.of(city));
        //when
        CityEntity result = localizationDbService.getCityFromDb(1L);
        //then
        assertEquals(city, result);
    }

    @Test
    void getCityFromDbShouldThrowEntityNotFoundExceptionWhenMissing() {
        //given
        when(cityRepository.findById(99L)).thenReturn(Optional.empty());
        //when
        //then
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> localizationDbService.getCityFromDb(99L)
        );
        assertTrue(exception.getMessage().contains("99"));
    }

    @Test
    void removeCityFromDbShouldPass() {
        //given
        CityEntity city = CityEntity.builder()
                .id(1L)
                .name("Katowice")
                .build();
        when(cityRepository.findById(1L)).thenReturn(Optional.of(city));
        //when
        localizationDbService.removeCityFromDb(1L);
        //then
        verify(cityRepository).delete(city);
    }

    @Test
    void removeCityFromDbShouldThrowEntityNotFoundExceptionWhenMissing() {
        //given
        when(cityRepository.findById(99L)).thenReturn(Optional.empty());
        //when
        //then
        assertThrows(
                EntityNotFoundException.class,
                () -> localizationDbService.removeCityFromDb(99L)
        );
        verify(cityRepository, never()).delete(any());
    }

    @Test
    void getCitiesFromDbShouldPass() {
        //given
        List<CityEntity> vals = List.of(
                new CityEntity(1L, "Warszawa",
                        52.22977,
                        21.01178,
                        "Europe/Warsaw",
                        "Polska",
                        "PL",
                        "Województwo mazowieckie", emptyList())
        );
        when(cityRepository.findAll()).thenReturn(vals);
        //when
        List<CityDto> allCitiesFromDB = localizationDbService.getAllCitiesFromDB();
        //then
        assertFalse(allCitiesFromDB.isEmpty());
        assertEquals(allCitiesFromDB.getFirst().getId(), vals.getFirst().getId());
        assertEquals(allCitiesFromDB.getFirst().getLongitude(), vals.getFirst().getLongitude());
        assertEquals(allCitiesFromDB.getFirst().getLatitude(), vals.getFirst().getLatitude());
        assertEquals(allCitiesFromDB.getFirst().getTimezone(), vals.getFirst().getTimezone());
        assertEquals(allCitiesFromDB.getFirst().getName(), vals.getFirst().getName());
        assertEquals(allCitiesFromDB.getFirst().getCountry(), vals.getFirst().getCountry());
        assertEquals(allCitiesFromDB.getFirst().getCountryCode(), vals.getFirst().getCountryCode());
    }

}