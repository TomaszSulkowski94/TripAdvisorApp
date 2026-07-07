package com.advisor.app.localization.model;

import com.advisor.app.auth.model.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;


/***
 *
 * This object is used to map data from DB and used in UserController Calls (related to saved data)
 *
 */

@Entity
@Table(name = "cities")
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Builder
public class CityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private String timezone;

    @Column(nullable = false)
    private String country;

    @Column(name = "country_code", nullable = false, length = 10)
    private String countryCode;

    @Column(name = "district")
    private String district;

    @ManyToMany(mappedBy = "favouritePlaces", fetch = FetchType.LAZY)
    private List<User> users;

    public CityDto mapToCityDTO() {
        return new CityDto.CityDtoBuilder()
                .id(id)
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
