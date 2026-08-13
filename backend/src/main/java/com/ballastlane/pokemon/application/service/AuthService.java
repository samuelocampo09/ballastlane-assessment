package com.ballastlane.pokemon.application.service;

import com.ballastlane.pokemon.application.dto.AuthResponse;
import com.ballastlane.pokemon.application.dto.LoginRequest;
import com.ballastlane.pokemon.application.dto.RegisterRequest;
import com.ballastlane.pokemon.domain.exception.BusinessException;
import com.ballastlane.pokemon.domain.model.User;
import com.ballastlane.pokemon.domain.port.PasswordEncoderPort;
import com.ballastlane.pokemon.domain.port.TokenPort;
import com.ballastlane.pokemon.domain.port.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenPort tokenPort;

    public AuthService(
            UserRepositoryPort userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenPort tokenPort
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenPort = tokenPort;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email is already registered");
        }

        User user = new User(
                request.username().trim(),
                request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()),
                User.Role.USER
        );

        User saved = userRepository.save(user);
        String token = tokenPort.generateToken(saved);
        return new AuthResponse(token, saved.getUsername(), saved.getEmail(), saved.getRole().name());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BusinessException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("Invalid username or password");
        }

        String token = tokenPort.generateToken(user);
        return new AuthResponse(token, user.getUsername(), user.getEmail(), user.getRole().name());
    }
}
