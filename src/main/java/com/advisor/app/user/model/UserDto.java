package com.advisor.app.user.model;

import com.advisor.app.localization.model.CityDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserDto {

    private final Long id;
    private final String username;
    private final String roles;
    private final List<CityDto> favouritePlaces;
}
