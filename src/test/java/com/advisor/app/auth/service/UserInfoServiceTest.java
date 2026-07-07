package com.advisor.app.auth.service;

import com.advisor.app.auth.model.User;
import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.user.model.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.advisor.app.auth.model.Role.ROLE_USER;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserInfoServiceTest {

    @InjectMocks
    private UserInfoService userInfoService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void loadUserByUsernameShouldPass() {
        //given
        String userName = "JohnDoe@example.com";
        //when
        when(userRepository.findByEmail(anyString())).thenReturn(prepareUser());
        UserDetails userDetails = userInfoService.loadUserByUsername(userName);
        //then
        assertNotNull(userDetails);
        assertEquals("JohnDoe@example.com", userDetails.getUsername());
    }

    @Test
    void loadUserByUsernameShouldThrowExceptionWithEmptyUser() {
        //given
        String userName = "JohnDoe@example.com";
        //when
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        //then
        assertThrows(UsernameNotFoundException.class, () -> userInfoService.loadUserByUsername(userName));
        verify(userRepository, times(1)).findByEmail(anyString());
    }

    @Test
    void addUserToDatabaseShouldPass() {
        User user = prepareUser().get();
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        //when
        User result = userInfoService.addUser(user);
        //then
        assertEquals(user.getEmail(), result.getEmail());
        assertEquals(user.getRoles(), result.getRoles());
        assertEquals(user.getId(), result.getId());
        assertEquals(user.getUsername(), result.getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void removeUserByNameShouldReturnSuccessMessage() {
        //given
        String username = "JohnDoe@example.com";
        //when
        String result = userInfoService.removeUserByName(username);
        //then
        assertEquals("User {JohnDoe@example.com} removed successfully", result);
        verify(userRepository, times(1)).deleteByUsername(username);
    }

    private Optional<User> prepareUser() {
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
        User user = new User(1L, "JohnDoe", "JohnDoe@example.com", "samplePass", favouritePlaces, ROLE_USER.getROLE());

        return Optional.of(user);
    }
}