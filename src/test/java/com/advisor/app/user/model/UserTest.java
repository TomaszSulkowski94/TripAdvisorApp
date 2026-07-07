package com.advisor.app.user.model;

import com.advisor.app.auth.model.User;
import com.advisor.app.localization.model.CityEntity;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static com.advisor.app.auth.model.Role.ROLE_USER;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {

    @Test
    void mapToDto() {
        //given
        Long id = 1L;
        String userName = "JohnDoe";
        String email = "JohnDoe@example.com";

        List<CityEntity> favouritePlaces = List.of(
                new CityEntity(
                        1L,
                        "Warsaw",
                        52.2297,
                        21.0122,
                        "Europe/Warsaw",
                        "Poland",
                        "PL",
                        "Masovian",
                        Collections.emptyList()
                )
        );
        User user = new User(id, userName, email, "samplePass", favouritePlaces, ROLE_USER.getROLE());
        //when
        UserDto userDto = user.mapToDto();
        //then
        assertEquals(id, userDto.getId());
        assertEquals(userName, userDto.getUsername());
        assertEquals("Warsaw", userDto.getFavouritePlaces().getFirst().getName());
        assertEquals("Masovian", userDto.getFavouritePlaces().getFirst().getDistrict());
        assertEquals("Europe/Warsaw", userDto.getFavouritePlaces().getFirst().getTimezone());
        assertEquals("Poland", userDto.getFavouritePlaces().getFirst().getCountry());
        assertEquals("PL", userDto.getFavouritePlaces().getFirst().getCountryCode());
        assertEquals(52.2297, userDto.getFavouritePlaces().getFirst().getLatitude());
        assertEquals(21.0122, userDto.getFavouritePlaces().getFirst().getLongitude());
    }
}