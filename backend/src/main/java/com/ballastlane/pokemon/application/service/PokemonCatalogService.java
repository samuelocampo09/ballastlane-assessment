package com.ballastlane.pokemon.application.service;

import com.ballastlane.pokemon.application.dto.PageResponse;
import com.ballastlane.pokemon.domain.exception.ResourceNotFoundException;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.PokemonSuggestion;
import com.ballastlane.pokemon.domain.port.PokeApiPort;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PokemonCatalogService {

    private final PokeApiPort pokeApiPort;

    public PokemonCatalogService(PokeApiPort pokeApiPort) {
        this.pokeApiPort = pokeApiPort;
    }

    public PageResponse<Pokemon> listPokemon(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = safePage * safeSize;

        var content = pokeApiPort.listPokemon(offset, safeSize);
        int total = pokeApiPort.countPokemon();
        int totalPages = (int) Math.ceil((double) total / safeSize);

        return new PageResponse<>(content, safePage, safeSize, total, totalPages);
    }

    public Pokemon getPokemonDetails(String nameOrId) {
        Pokemon pokemon = pokeApiPort.getPokemonDetails(nameOrId);
        if (pokemon == null) {
            throw new ResourceNotFoundException("Pokemon not found: " + nameOrId);
        }
        return pokemon;
    }

    public List<PokemonSuggestion> suggestPokemon(String query, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        return pokeApiPort.suggestPokemon(query, safeLimit);
    }
}
