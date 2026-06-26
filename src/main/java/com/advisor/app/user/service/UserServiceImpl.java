package com.advisor.app.user.service;

import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityRepository;
import com.advisor.app.user.model.User;
import com.advisor.app.user.model.UserDto;
import com.advisor.app.user.model.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CityRepository cityRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, CityRepository cityRepository) {
        this.userRepository = userRepository;
        this.cityRepository = cityRepository;
    }

    @Override
    public void removeUserByName(String userName) {
        userRepository.deleteByUserName(userName);
    }

    @Override
    public UserDto getUserDtoById(Long userId) {
        return getUserById(userId).mapToDto();
    }

    private User getUserById(Long userId) {
        log.info("Getting user by id {}", userId);
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("Not found user with id {%d}".formatted(userId));
        }
        return user.get();
    }

    @Override
    public UserDto getUserByName(String userName) {
        return userRepository.findByUserName(userName).get().mapToDto();
    }

    @Override
    public UserDto removeFavouritePlaces(Long userId) {
        User user = getUserById(userId);
        user.setFavouritePlaces(new ArrayList<>());
        return userRepository.save(user).mapToDto();
    }

    @Override
    public UserDto removeFavouritePlaceFromUser(Long userId, Long cityId) {
        User user = getUserById(userId);
        List<CityEntity> favouritePlaces = user.getFavouritePlaces();
        CityEntity cityEntityToRemove = favouritePlaces.stream().filter(city -> Objects.equals(city.getId(), cityId)).findAny().orElseThrow(() -> new EntityNotFoundException("Not found city with id {%d} associated to user {%d}".formatted(cityId, userId)));
        favouritePlaces.remove(cityEntityToRemove);
        user.setFavouritePlaces(favouritePlaces);
        return userRepository.save(user).mapToDto();
    }

    @Override
    public UserDto addNewCityToFavouritePlaces(Long userId, Long cityId) {
        User userById = getUserById(userId);
        List<CityEntity> favouritePlaces = userById.getFavouritePlaces();
        CityEntity cityEntityToAdd = cityRepository.findById(cityId).get();
        favouritePlaces.add(cityEntityToAdd);
        userById.setFavouritePlaces(favouritePlaces);
        return userRepository.save(userById).mapToDto();
    }

    @Override
    public List<CityDto> getFavouriteCities(Long userId) {
        return getUserById(userId).getFavouritePlaces()
                .stream()
                .map(CityEntity::mapToCityDTO)
                .toList();
    }

    @Override
    public List<UserDto> getUsers() {
        log.info("Getting all users from DB");
        return userRepository.findAll()
                .stream()
                .map(User::mapToDto)
                .toList();
    }
}
