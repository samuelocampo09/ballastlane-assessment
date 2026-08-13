package com.ballastlane.pokemon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ballastlane.pokemon.application.dto.PageResponse;
import com.ballastlane.pokemon.domain.exception.ResourceNotFoundException;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.PokemonSuggestion;
import com.ballastlane.pokemon.domain.port.PokeApiPort;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PokemonCatalogServiceTest {

    @Mock
    private PokeApiPort pokeApiPort;

    private PokemonCatalogService service;

    @BeforeEach
    void setUp() {
        service = new PokemonCatalogService(pokeApiPort);
    }

    @Test
    void listPokemon_returnsPaginatedResponse() {
        Pokemon pokemon = new Pokemon();
        pokemon.setName("bulbasaur");

        when(pokeApiPort.listPokemon(0, 12)).thenReturn(List.of(pokemon));
        when(pokeApiPort.countPokemon()).thenReturn(1302);

        PageResponse<Pokemon> response = service.listPokemon(0, 12);

        assertThat(response.content()).hasSize(1);
        assertThat(response.page()).isEqualTo(0);
        assertThat(response.size()).isEqualTo(12);
        assertThat(response.totalElements()).isEqualTo(1302);
        assertThat(response.totalPages()).isEqualTo(109);
    }

    @Test
    void listPokemon_clampsInvalidPaging() {
        when(pokeApiPort.listPokemon(0, 1)).thenReturn(List.of());
        when(pokeApiPort.countPokemon()).thenReturn(0);

        PageResponse<Pokemon> response = service.listPokemon(-5, 0);

        assertThat(response.page()).isEqualTo(0);
        assertThat(response.size()).isEqualTo(1);
    }

    @Test
    void getPokemonDetails_returnsPokemon() {
        Pokemon pokemon = new Pokemon();
        pokemon.setName("pikachu");
        when(pokeApiPort.getPokemonDetails("pikachu")).thenReturn(pokemon);

        assertThat(service.getPokemonDetails("pikachu").getName()).isEqualTo("pikachu");
    }

    @Test
    void getPokemonDetails_throwsWhenMissing() {
        when(pokeApiPort.getPokemonDetails("missing")).thenReturn(null);

        assertThatThrownBy(() -> service.getPokemonDetails("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    @Test
    void suggestPokemon_delegatesWithClampedLimit() {
        List<PokemonSuggestion> suggestions = List.of(new PokemonSuggestion(25, "pikachu"));
        when(pokeApiPort.suggestPokemon("pika", 20)).thenReturn(suggestions);

        assertThat(service.suggestPokemon("pika", 100)).containsExactlyElementsOf(suggestions);
        verify(pokeApiPort).suggestPokemon("pika", 20);
    }

    @Test
    void suggestPokemon_usesMinimumLimitOfOne() {
        when(pokeApiPort.suggestPokemon("a", 1)).thenReturn(List.of());

        service.suggestPokemon("a", 0);

        verify(pokeApiPort).suggestPokemon("a", 1);
    }
}
