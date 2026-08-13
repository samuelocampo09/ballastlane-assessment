package com.ballastlane.pokemon.infrastructure.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ballastlane.pokemon.domain.exception.ResourceNotFoundException;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.PokemonSuggestion;
import java.io.IOException;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

class PokeApiClientTest {

    private MockWebServer server;
    private PokeApiClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        String baseUrl = server.url("/").toString().replaceAll("/$", "");
        client = new PokeApiClient(WebClient.builder(), baseUrl);
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void getPokemonDetails_mapsCoreFieldsDescriptionAndEvolution() {
        server.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "id": 25,
                          "name": "pikachu",
                          "weight": 60,
                          "sprites": {
                            "front_default": "https://example.com/sprite.png",
                            "other": {
                              "official-artwork": {
                                "front_default": "https://example.com/art.png"
                              }
                            }
                          },
                          "types": [{"type": {"name": "electric"}}],
                          "abilities": [{"ability": {"name": "static"}}],
                          "stats": [{"stat": {"name": "speed"}, "base_stat": 90}],
                          "species": {"url": "https://pokeapi.co/api/v2/pokemon-species/25/"}
                        }
                        """));
        server.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "flavor_text_entries": [
                            {
                              "flavor_text": "When several of these\\nPOKéMON gather,",
                              "language": {"name": "en"}
                            }
                          ],
                          "evolution_chain": {"url": "https://pokeapi.co/api/v2/evolution-chain/10/"}
                        }
                        """));
        server.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "chain": {
                            "species": {"name": "pichu"},
                            "evolves_to": [
                              {
                                "species": {"name": "pikachu"},
                                "evolves_to": [
                                  {
                                    "species": {"name": "raichu"},
                                    "evolves_to": []
                                  }
                                ]
                              }
                            ]
                          }
                        }
                        """));

        Pokemon pokemon = client.getPokemonDetails("Pikachu");

        assertThat(pokemon.getPokeApiId()).isEqualTo(25);
        assertThat(pokemon.getName()).isEqualTo("pikachu");
        assertThat(pokemon.getMass()).isEqualTo(6.0);
        assertThat(pokemon.getCategories()).containsExactly("electric");
        assertThat(pokemon.getSkills()).containsExactly("static");
        assertThat(pokemon.getStats()).hasSize(1);
        assertThat(pokemon.getStats().getFirst().getName()).isEqualTo("speed");
        assertThat(pokemon.getSpriteUrl()).isEqualTo("https://example.com/sprite.png");
        assertThat(pokemon.getImageUrl()).isEqualTo("https://example.com/art.png");
        assertThat(pokemon.getDescription()).contains("POKéMON gather");
        assertThat(pokemon.getEvolutionLine()).containsExactly("pichu", "pikachu", "raichu");
    }

    @Test
    void getPokemonDetails_throwsNotFound() {
        server.enqueue(new MockResponse().setResponseCode(404));

        assertThatThrownBy(() -> client.getPokemonDetails("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    @Test
    void suggestPokemon_filtersByNameAndId() {
        server.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {"count": 3, "results": []}
                        """));
        server.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "count": 3,
                          "results": [
                            {"name": "bulbasaur", "url": "https://pokeapi.co/api/v2/pokemon/1/"},
                            {"name": "pikachu", "url": "https://pokeapi.co/api/v2/pokemon/25/"},
                            {"name": "pichu", "url": "https://pokeapi.co/api/v2/pokemon/172/"}
                          ]
                        }
                        """));

        List<PokemonSuggestion> suggestions = client.suggestPokemon("pi", 10);

        assertThat(suggestions).extracting(PokemonSuggestion::name)
                .containsExactly("pichu", "pikachu");
    }

    @Test
    void suggestPokemon_returnsEmptyForBlankQuery() {
        assertThat(client.suggestPokemon("  ", 5)).isEmpty();
        assertThat(server.getRequestCount()).isZero();
    }

    @Test
    void countPokemon_readsTotal() {
        server.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {"count": 1302, "results": []}
                        """));

        assertThat(client.countPokemon()).isEqualTo(1302);
    }
}
