package com.advisor.app.user.service;

import com.advisor.app.user.model.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

//@ExtendWith(MockitoExtension.class)
//class AuthServiceImplTest {
//
//    @Mock
//    private UserRepository userRepository;
//
//    @InjectMocks
//    private AuthServiceImpl authService;
//
//
//    @Test
//    void removeUserByNameShouldCallRepository() {
//        // when
//        authService.removeUserByName("jankowalski");
//        // then
//        verify(userRepository).deleteByUserName("jankowalski");
//    }
//}