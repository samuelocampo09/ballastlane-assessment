package com.ballastlane.pokemon.infrastructure.persistence;

import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.port.PokemonRepositoryPort;
import com.ballastlane.pokemon.infrastructure.persistence.mapper.PokemonMapper;
import com.ballastlane.pokemon.infrastructure.persistence.repository.SpringDataPokemonRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class PokemonRepositoryAdapter implements PokemonRepositoryPort {

    private final SpringDataPokemonRepository repository;
    private final PokemonMapper mapper;

    public PokemonRepositoryAdapter(SpringDataPokemonRepository repository, PokemonMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Pokemon save(Pokemon pokemon) {
        return mapper.toDomain(repository.save(mapper.toEntity(pokemon)));
    }

    @Override
    public Optional<Pokemon> findByIdForOwner(Long id, String ownerUsername) {
        return repository.findByIdAndOwnerUsername(id, ownerUsername).map(mapper::toDomain);
    }

    @Override
    public Optional<Pokemon> findByPokeApiIdForOwner(Integer pokeApiId, String ownerUsername) {
        return repository.findByPokeApiIdAndOwnerUsername(pokeApiId, ownerUsername).map(mapper::toDomain);
    }

    @Override
    public List<Pokemon> findAllByOwner(String ownerUsername) {
        return repository.findByOwnerUsernameOrderByIdAsc(ownerUsername).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteByIdForOwner(Long id, String ownerUsername) {
        repository.deleteByIdAndOwnerUsername(id, ownerUsername);
    }

    @Override
    public boolean existsByIdForOwner(Long id, String ownerUsername) {
        return repository.existsByIdAndOwnerUsername(id, ownerUsername);
    }
}
