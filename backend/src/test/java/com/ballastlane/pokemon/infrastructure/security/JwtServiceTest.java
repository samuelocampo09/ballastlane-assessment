package com.ballastlane.pokemon.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.ballastlane.pokemon.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "BallastLanePokemonInterviewSecretKeyMustBeLongEnoughForHS256Security2026",
                60_000L
        );
    }

    @Test
    void generateToken_andValidateRoundTrip() {
        User user = new User("demo", "demo@ballastlane.local", "hash", User.Role.USER);

        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("demo");
        assertThat(jwtService.isValid(token, "demo")).isTrue();
        assertThat(jwtService.isValid(token, "other")).isFalse();
    }

    @Test
    void isValid_rejectsTamperedToken() {
        User user = new User("demo", "demo@ballastlane.local", "hash", User.Role.USER);
        String token = jwtService.generateToken(user) + "x";

        try {
            boolean valid = jwtService.isValid(token, "demo");
            assertThat(valid).isFalse();
        } catch (Exception ex) {
            assertThat(ex).isNotNull();
        }
    }
}
