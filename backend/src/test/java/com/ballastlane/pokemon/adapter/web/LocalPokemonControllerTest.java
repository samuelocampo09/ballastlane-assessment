package com.ballastlane.pokemon.adapter.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ballastlane.pokemon.adapter.web.controller.LocalPokemonController;
import com.ballastlane.pokemon.adapter.web.exception.GlobalExceptionHandler;
import com.ballastlane.pokemon.application.service.LocalPokemonService;
import com.ballastlane.pokemon.domain.exception.ResourceNotFoundException;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.infrastructure.security.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = LocalPokemonController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class LocalPokemonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LocalPokemonService localPokemonService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private Authentication demoUser() {
        return new UsernamePasswordAuthenticationToken(
                "demo",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }

    @Test
    void update_returns404WhenMissing() throws Exception {
        when(localPokemonService.updateLocal(eq("demo"), eq(99L), any()))
                .thenThrow(new ResourceNotFoundException("Local Pokemon not found with id: 99"));

        mockMvc.perform(put("/api/local/pokemon/99")
                        .principal(demoUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "localizedName", "Name",
                                "region", "Kanto",
                                "internalTag", "tag"
                        ))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Local Pokemon not found with id: 99"));
    }

    @Test
    void update_returns400ForInvalidPayload() throws Exception {
        mockMvc.perform(put("/api/local/pokemon/1")
                        .principal(demoUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findById_returnsPokemon() throws Exception {
        Pokemon pokemon = new Pokemon();
        pokemon.setId(1L);
        pokemon.setName("pikachu");
        pokemon.setLocalizedName("Pikachu");
        when(localPokemonService.findById("demo", 1L)).thenReturn(pokemon);

        mockMvc.perform(get("/api/local/pokemon/1").principal(demoUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("pikachu"));
    }

    @Test
    void sync_returnsCreated() throws Exception {
        Pokemon pokemon = new Pokemon();
        pokemon.setId(2L);
        pokemon.setName("charmander");
        when(localPokemonService.syncFromPokeApi("demo", "charmander")).thenReturn(pokemon);

        mockMvc.perform(post("/api/local/pokemon/sync/charmander").principal(demoUser()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("charmander"));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/local/pokemon/1").principal(demoUser()))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        doThrow(new ResourceNotFoundException("Local Pokemon not found with id: 99"))
                .when(localPokemonService).deleteLocal("demo", 99L);

        mockMvc.perform(delete("/api/local/pokemon/99").principal(demoUser()))
                .andExpect(status().isNotFound());
    }
}
