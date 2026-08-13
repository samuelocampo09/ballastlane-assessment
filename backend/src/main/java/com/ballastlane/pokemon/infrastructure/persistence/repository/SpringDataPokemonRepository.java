package com.ballastlane.pokemon.infrastructure.persistence.repository;

import com.ballastlane.pokemon.infrastructure.persistence.entity.PokemonEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPokemonRepository extends JpaRepository<PokemonEntity, Long> {

    List<PokemonEntity> findByOwnerUsernameOrderByIdAsc(String ownerUsername);

    Optional<PokemonEntity> findByIdAndOwnerUsername(Long id, String ownerUsername);

    Optional<PokemonEntity> findByPokeApiIdAndOwnerUsername(Integer pokeApiId, String ownerUsername);

    boolean existsByIdAndOwnerUsername(Long id, String ownerUsername);

    void deleteByIdAndOwnerUsername(Long id, String ownerUsername);
}
