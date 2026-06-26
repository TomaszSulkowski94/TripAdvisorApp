package com.advisor.app.user.service;

import com.advisor.app.localization.model.CityDto;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.localization.model.CityRepository;
import com.advisor.app.user.model.User;
import com.advisor.app.user.model.UserDto;
import com.advisor.app.user.model.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.openMocks;

class UserServiceTest {

    private UserService userService;
    private AutoCloseable mocks;

    @Mock
    private UserRepository userRepository;
    @Mock
    private CityRepository cityRepository;

    @BeforeEach
    void setUp() {
        mocks = openMocks(this);
        userService = new UserServiceImpl(userRepository, cityRepository);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void removeUserByNameShouldCallRepository() {
        // when
        userService.removeUserByName("jankowalski");
        // then
        verify(userRepository).deleteByUserName("jankowalski");
    }

    @Test
    void getUserDtoByIdShouldReturnDto() {
        // given
        when(userRepository.findById(1L)).thenReturn(Optional.of(prepareUser()));
        // when
        UserDto result = userService.getUserDtoById(1L);
        // then
        assertThat(result).isNotNull();
        assertThat(result.getUserName()).isEqualTo("jankowalski");
    }

    @Test
    void getUserDtoByIdShouldThrowWhenUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        // when
        // then
        assertThatThrownBy(() -> userService.getUserDtoById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getUserByNameShouldReturnDto() {
        // given
        when(userRepository.findByUserName("jankowalski")).thenReturn(Optional.of(prepareUser()));
        // when
        UserDto result = userService.getUserByName("jankowalski");
        // then
        assertThat(result).isNotNull();
        assertThat(result.getUserName()).isEqualTo("jankowalski");
    }

    @Test
    void getUserByNameShouldThrowWhenUserNotFound() {
        // given
        when(userRepository.findByUserName("nieznany")).thenReturn(Optional.empty());
        //when
        // then
        assertThatThrownBy(() -> userService.getUserByName("nieznany"))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void removeFavouritePlacesShouldClearListAndSave() {
        // given
        User user = prepareUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        // when
        UserDto result = userService.removeFavouritePlaces(1L);
        // then
        assertThat(result).isNotNull();
        assertThat(user.getFavouritePlaces()).isEmpty();
        verify(userRepository).save(user);
    }

    @Test
    void removeFavouritePlacesShouldThrowWhenUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        // when
        // then
        assertThatThrownBy(() -> userService.removeFavouritePlaces(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void removeFavouritePlaceFromUserShouldRemoveCityAndSave() {
        // given
        User user = prepareUser();
        CityEntity city = prepareCityEntity();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        // when
        userService.removeFavouritePlaceFromUser(1L, 1L);
        // then
        assertThat(user.getFavouritePlaces()).doesNotContain(city);
        verify(userRepository).save(user);
    }

    @Test
    void removeFavouritePlaceFromUserShouldThrowWhenCityNotAssociatedToUser() {
        // given
        when(userRepository.findById(1L)).thenReturn(Optional.of(prepareUser()));
        // then
        assertThatThrownBy(() -> userService.removeFavouritePlaceFromUser(1L, 99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99")
                .hasMessageContaining("1");
    }

    @Test
    void removeFavouritePlaceFromUserShouldThrowWhenUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        // then
        assertThatThrownBy(() -> userService.removeFavouritePlaceFromUser(99L, 1L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void addNewCityToFavouritePlacesShouldAddCityAndSave() {
        // given
        User user = prepareUser();
        CityEntity newCity = CityEntity.builder().id(2L).name("Kraków").build();
        user.setFavouritePlaces(new ArrayList<>());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cityRepository.findById(2L)).thenReturn(Optional.of(newCity));
        when(userRepository.save(user)).thenReturn(user);
        // when
        userService.addNewCityToFavouritePlaces(1L, 2L);
        // then
        assertThat(user.getFavouritePlaces()).contains(newCity);
        verify(userRepository).save(user);
    }

    @Test
    void addNewCityToFavouritePlacesShouldThrowWhenUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        // then
        assertThatThrownBy(() -> userService.addNewCityToFavouritePlaces(99L, 1L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void addNewCityToFavouritePlacesShouldThrowWhenCityNotFound() {
        // given
        User user = prepareUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cityRepository.findById(99L)).thenReturn(Optional.empty());
        // then
        assertThatThrownBy(() -> userService.addNewCityToFavouritePlaces(1L, 99L))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void getFavouriteCitiesShouldReturnMappedList() {
        // given
        User user = prepareUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        // when
        List<CityDto> result = userService.getFavouriteCities(1L);
        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Warszawa");
    }

    @Test
    void getFavouriteCitiesShouldReturnEmptyListWhenNoFavourites() {
        // given
        User user = prepareUser();
        user.setFavouritePlaces(new ArrayList<>());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        // when
        List<CityDto> result = userService.getFavouriteCities(1L);
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void getFavouriteCitiesShouldThrowWhenUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        // then
        assertThatThrownBy(() -> userService.getFavouriteCities(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getUsersShouldReturnAllUsers() {
        // given
        User user = prepareUser();
        User secondUser = User.builder().id(2L).userName("annowak").favouritePlaces(new ArrayList<>()).build();
        when(userRepository.findAll()).thenReturn(List.of(user, secondUser));
        // when
        List<UserDto> result = userService.getUsers();
        // then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(UserDto::getUserName)
                .containsExactlyInAnyOrder("jankowalski", "annowak");
    }

    @Test
    void getUsersShouldReturnEmptyListWhenNoUsers() {
        // given
        when(userRepository.findAll()).thenReturn(List.of());
        // when
        List<UserDto> result = userService.getUsers();
        // then
        assertThat(result).isEmpty();
    }

    private CityEntity prepareCityEntity() {
        return CityEntity.builder()
                .id(1L)
                .name("Warszawa")
                .build();
    }

    private User prepareUser() {
        return User.builder()
                .id(1L)
                .userName("jankowalski")
                .favouritePlaces(new ArrayList<>(List.of(prepareCityEntity())))
                .build();
    }
}