package com.ballastlane.pokemon.application.dto;

public record AuthResponse(
        String token,
        String username,
        String email,
        String role
) {
}
