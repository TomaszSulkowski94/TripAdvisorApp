package com.advisor.app.user.service;

import com.advisor.app.localization.model.CityDto;
import com.advisor.app.user.model.UserDto;

import java.util.List;

public interface UserService {

    UserDto getUserDtoById(Long userId);

    UserDto getUserByName(String userName);

    UserDto removeFavouritePlaces(Long userId);

    UserDto addNewCityToFavouritePlaces(Long userId, Long cityId);

    List<CityDto> getFavouriteCities(Long userId);

    List<UserDto> getUsers();

    UserDto removeFavouritePlaceFromUser(Long userId, Long cityId);
}

