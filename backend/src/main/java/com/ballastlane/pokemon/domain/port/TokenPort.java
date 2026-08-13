package com.ballastlane.pokemon.domain.port;

import com.ballastlane.pokemon.domain.model.User;

public interface TokenPort {

    String generateToken(User user);

    String extractUsername(String token);

    boolean isValid(String token, String username);
}
