package com.ballastlane.pokemon.domain.port;

import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.PokemonSuggestion;
import java.util.List;

public interface PokeApiPort {

    List<Pokemon> listPokemon(int offset, int limit);

    Pokemon getPokemonDetails(String nameOrId);

    int countPokemon();

    List<PokemonSuggestion> suggestPokemon(String query, int limit);
}
