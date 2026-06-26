package com.advisor.app.localization.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CityEntityTest {

    @Test
    void mapToCityDTO() {
        //given
        CityEntity sourceEntity = CityEntity.builder()
                .id(100L)
                .name("Katowice")
                .latitude(50.2649)
                .longitude(19.0238)
                .timezone("Europe/Warsaw")
                .country("Poland")
                .countryCode("PL")
                .district("Silesia")
                .build();

        //when
        CityDto resultDto = sourceEntity.mapToCityDTO();
        //then
        assertNotNull(resultDto, "The resulting DTO should not be null");
        assertEquals(100L, resultDto.getId());
        assertEquals("Katowice", resultDto.getName());
        assertEquals(50.2649, resultDto.getLatitude(), 0.0001);
        assertEquals(19.0238, resultDto.getLongitude(), 0.0001);
        assertEquals("Europe/Warsaw", resultDto.getTimezone());
        assertEquals("Poland", resultDto.getCountry());
        assertEquals("PL", resultDto.getCountryCode());
        assertEquals("Silesia", resultDto.getDistrict());
    }
}