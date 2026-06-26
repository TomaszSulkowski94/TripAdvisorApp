package com.advisor.app.localization.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;


/***
 *
 * This object is used to map data from DB and used in UserController Calls (related to saved data)
 *
 */


@Getter
@AllArgsConstructor
@Builder
public class CityDto {

    private final Long id;
    private final String name;
    private final double latitude;
    private final double longitude;
    private final String timezone;
    private final String country;
    private final String countryCode;
    private final String district;

    public CityEntity mapToEntity() {
        return CityEntity.builder()
                .id(null)
                .name(name)
                .latitude(latitude)
                .longitude(longitude)
                .timezone(timezone)
                .country(country)
                .countryCode(countryCode)
                .district(district)
                .build();
    }

}
