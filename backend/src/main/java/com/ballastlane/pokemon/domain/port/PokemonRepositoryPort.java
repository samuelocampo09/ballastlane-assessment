package com.ballastlane.pokemon.domain.port;

import com.ballastlane.pokemon.domain.model.Pokemon;
import java.util.List;
import java.util.Optional;

public interface PokemonRepositoryPort {

    Pokemon save(Pokemon pokemon);

    Optional<Pokemon> findByIdForOwner(Long id, String ownerUsername);

    Optional<Pokemon> findByPokeApiIdForOwner(Integer pokeApiId, String ownerUsername);

    List<Pokemon> findAllByOwner(String ownerUsername);

    void deleteByIdForOwner(Long id, String ownerUsername);

    boolean existsByIdForOwner(Long id, String ownerUsername);
}
