package com.ballastlane.pokemon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ballastlane.pokemon.application.dto.AuthResponse;
import com.ballastlane.pokemon.application.dto.LoginRequest;
import com.ballastlane.pokemon.application.dto.RegisterRequest;
import com.ballastlane.pokemon.domain.exception.BusinessException;
import com.ballastlane.pokemon.domain.model.User;
import com.ballastlane.pokemon.domain.port.PasswordEncoderPort;
import com.ballastlane.pokemon.domain.port.TokenPort;
import com.ballastlane.pokemon.domain.port.UserRepositoryPort;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    @Mock
    private TokenPort tokenPort;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, tokenPort);
    }

    @Test
    void register_createsUserAndReturnsToken() {
        RegisterRequest request = new RegisterRequest("ash", "ash@pokemon.com", "password");

        when(userRepository.existsByUsername("ash")).thenReturn(false);
        when(userRepository.existsByEmail("ash@pokemon.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });
        when(tokenPort.generateToken(any(User.class))).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.username()).isEqualTo("ash");
        assertThat(response.role()).isEqualTo("USER");
    }

    @Test
    void register_rejectsDuplicateUsername() {
        when(userRepository.existsByUsername("ash")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("ash", "ash@pokemon.com", "password")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Username is already taken");

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_rejectsDuplicateEmail() {
        when(userRepository.existsByUsername("misty")).thenReturn(false);
        when(userRepository.existsByEmail("misty@pokemon.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("misty", "misty@pokemon.com", "password")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email is already registered");

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_returnsTokenForValidCredentials() {
        User user = new User("ash", "ash@pokemon.com", "hashed", User.Role.USER);
        when(userRepository.findByUsername("ash")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashed")).thenReturn(true);
        when(tokenPort.generateToken(user)).thenReturn("jwt-token");

        AuthResponse response = authService.login(new LoginRequest("ash", "password"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.username()).isEqualTo("ash");
        assertThat(response.email()).isEqualTo("ash@pokemon.com");
    }

    @Test
    void login_rejectsUnknownUser() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("unknown", "password")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid username or password");
    }

    @Test
    void login_rejectsInvalidPassword() {
        User user = new User("ash", "ash@pokemon.com", "hashed", User.Role.USER);
        when(userRepository.findByUsername("ash")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("ash", "wrong")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid username or password");
    }
}
