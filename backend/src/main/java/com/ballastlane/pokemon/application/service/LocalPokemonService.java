package com.ballastlane.pokemon.application.service;

import com.ballastlane.pokemon.application.dto.UpdateLocalPokemonRequest;
import com.ballastlane.pokemon.domain.exception.BusinessException;
import com.ballastlane.pokemon.domain.exception.ResourceNotFoundException;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.port.PokeApiPort;
import com.ballastlane.pokemon.domain.port.PokemonRepositoryPort;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LocalPokemonService {

    private final PokemonRepositoryPort pokemonRepository;
    private final PokeApiPort pokeApiPort;

    public LocalPokemonService(PokemonRepositoryPort pokemonRepository, PokeApiPort pokeApiPort) {
        this.pokemonRepository = pokemonRepository;
        this.pokeApiPort = pokeApiPort;
    }

    @Transactional
    public Pokemon syncFromPokeApi(String ownerUsername, String nameOrId) {
        requireOwner(ownerUsername);

        Pokemon remote = pokeApiPort.getPokemonDetails(nameOrId);
        if (remote == null) {
            throw new ResourceNotFoundException("Pokemon not found in PokeAPI: " + nameOrId);
        }

        Pokemon local = pokemonRepository.findByPokeApiIdForOwner(remote.getPokeApiId(), ownerUsername)
                .orElseGet(Pokemon::new);

        local.setOwnerUsername(ownerUsername);
        local.setPokeApiId(remote.getPokeApiId());
        local.setName(remote.getName());
        local.setSpriteUrl(remote.getSpriteUrl());
        local.setImageUrl(remote.getImageUrl());
        local.setCategories(remote.getCategories());
        local.setMass(remote.getMass());
        local.setSkills(remote.getSkills());
        local.setStats(remote.getStats());
        local.setDescription(remote.getDescription());
        local.setEvolutionLine(remote.getEvolutionLine());

        if (local.getLocalizedName() == null || local.getLocalizedName().isBlank()) {
            local.setLocalizedName(capitalize(remote.getName()));
        }
        if (local.getRegion() == null || local.getRegion().isBlank()) {
            local.setRegion("Kanto");
        }
        if (local.getInternalTag() == null || local.getInternalTag().isBlank()) {
            local.setInternalTag("synced");
        }

        return pokemonRepository.save(local);
    }

    @Transactional(readOnly = true)
    public List<Pokemon> findAllLocal(String ownerUsername) {
        requireOwner(ownerUsername);
        return pokemonRepository.findAllByOwner(ownerUsername);
    }

    @Transactional(readOnly = true)
    public Pokemon findById(String ownerUsername, Long id) {
        requireOwner(ownerUsername);
        return pokemonRepository.findByIdForOwner(id, ownerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Local Pokemon not found with id: " + id));
    }

    @Transactional
    public Pokemon updateLocal(String ownerUsername, Long id, UpdateLocalPokemonRequest request) {
        requireOwner(ownerUsername);
        if (request == null) {
            throw new BusinessException("Request body is required");
        }

        Pokemon pokemon = findById(ownerUsername, id);
        pokemon.applyLocalUpdates(request.localizedName(), request.region(), request.internalTag());
        return pokemonRepository.save(pokemon);
    }

    @Transactional
    public void deleteLocal(String ownerUsername, Long id) {
        requireOwner(ownerUsername);
        if (!pokemonRepository.existsByIdForOwner(id, ownerUsername)) {
            throw new ResourceNotFoundException("Local Pokemon not found with id: " + id);
        }
        pokemonRepository.deleteByIdForOwner(id, ownerUsername);
    }

    private void requireOwner(String ownerUsername) {
        if (ownerUsername == null || ownerUsername.isBlank()) {
            throw new BusinessException("Authenticated user is required");
        }
    }

    private String capitalize(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
