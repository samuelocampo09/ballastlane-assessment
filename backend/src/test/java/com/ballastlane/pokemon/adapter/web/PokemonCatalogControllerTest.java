package com.ballastlane.pokemon.adapter.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ballastlane.pokemon.adapter.web.controller.PokemonCatalogController;
import com.ballastlane.pokemon.adapter.web.exception.GlobalExceptionHandler;
import com.ballastlane.pokemon.application.dto.PageResponse;
import com.ballastlane.pokemon.application.service.PokemonCatalogService;
import com.ballastlane.pokemon.domain.exception.ResourceNotFoundException;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.PokemonSuggestion;
import com.ballastlane.pokemon.infrastructure.security.JwtAuthenticationFilter;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = PokemonCatalogController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class PokemonCatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PokemonCatalogService catalogService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void list_returnsPage() throws Exception {
        Pokemon pokemon = new Pokemon();
        pokemon.setName("bulbasaur");
        when(catalogService.listPokemon(0, 12))
                .thenReturn(new PageResponse<>(List.of(pokemon), 0, 12, 1, 1));

        mockMvc.perform(get("/api/pokemon").param("page", "0").param("size", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("bulbasaur"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void details_returns404WhenMissing() throws Exception {
        when(catalogService.getPokemonDetails("missing"))
                .thenThrow(new ResourceNotFoundException("Pokemon not found: missing"));

        mockMvc.perform(get("/api/pokemon/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Pokemon not found: missing"));
    }

    @Test
    void suggestions_returnsMatches() throws Exception {
        when(catalogService.suggestPokemon("pika", 8))
                .thenReturn(List.of(new PokemonSuggestion(25, "pikachu")));

        mockMvc.perform(get("/api/pokemon/suggestions").param("q", "pika").param("limit", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("pikachu"))
                .andExpect(jsonPath("$[0].pokeApiId").value(25));
    }
}
