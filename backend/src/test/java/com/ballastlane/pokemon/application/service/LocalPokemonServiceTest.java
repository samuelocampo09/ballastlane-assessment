package com.ballastlane.pokemon.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ballastlane.pokemon.application.dto.UpdateLocalPokemonRequest;
import com.ballastlane.pokemon.domain.exception.BusinessException;
import com.ballastlane.pokemon.domain.exception.ResourceNotFoundException;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.port.PokeApiPort;
import com.ballastlane.pokemon.domain.port.PokemonRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LocalPokemonServiceTest {

    private static final String OWNER = "alice";

    @Mock
    private PokemonRepositoryPort pokemonRepository;

    @Mock
    private PokeApiPort pokeApiPort;

    private LocalPokemonService service;

    @BeforeEach
    void setUp() {
        service = new LocalPokemonService(pokemonRepository, pokeApiPort);
    }

    @Test
    void syncFromPokeApi_persistsRemotePokemonWithDefaults() {
        Pokemon remote = new Pokemon();
        remote.setPokeApiId(25);
        remote.setName("pikachu");
        remote.setCategories(List.of("electric"));
        remote.setMass(6.0);
        remote.setSkills(List.of("static"));

        when(pokeApiPort.getPokemonDetails("pikachu")).thenReturn(remote);
        when(pokemonRepository.findByPokeApiIdForOwner(25, OWNER)).thenReturn(Optional.empty());
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pokemon saved = service.syncFromPokeApi(OWNER, "pikachu");

        assertThat(saved.getOwnerUsername()).isEqualTo(OWNER);
        assertThat(saved.getName()).isEqualTo("pikachu");
        assertThat(saved.getLocalizedName()).isEqualTo("Pikachu");
        assertThat(saved.getRegion()).isEqualTo("Kanto");
        assertThat(saved.getInternalTag()).isEqualTo("synced");
        verify(pokemonRepository).save(any(Pokemon.class));
    }

    @Test
    void syncFromPokeApi_preservesExistingProprietaryFields() {
        Pokemon remote = new Pokemon();
        remote.setPokeApiId(1);
        remote.setName("bulbasaur");

        Pokemon existing = new Pokemon();
        existing.setId(10L);
        existing.setOwnerUsername(OWNER);
        existing.setPokeApiId(1);
        existing.setLocalizedName("Bulba LATAM");
        existing.setRegion("Johto");
        existing.setInternalTag("priority");

        when(pokeApiPort.getPokemonDetails("bulbasaur")).thenReturn(remote);
        when(pokemonRepository.findByPokeApiIdForOwner(1, OWNER)).thenReturn(Optional.of(existing));
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pokemon saved = service.syncFromPokeApi(OWNER, "bulbasaur");

        assertThat(saved.getId()).isEqualTo(10L);
        assertThat(saved.getOwnerUsername()).isEqualTo(OWNER);
        assertThat(saved.getLocalizedName()).isEqualTo("Bulba LATAM");
        assertThat(saved.getRegion()).isEqualTo("Johto");
        assertThat(saved.getInternalTag()).isEqualTo("priority");
    }

    @Test
    void syncFromPokeApi_throwsWhenRemoteMissing() {
        when(pokeApiPort.getPokemonDetails("missing")).thenReturn(null);

        assertThatThrownBy(() -> service.syncFromPokeApi(OWNER, "missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");

        verify(pokemonRepository, never()).save(any());
    }

    @Test
    void updateLocal_updatesProprietaryFields() {
        Pokemon existing = new Pokemon();
        existing.setId(1L);
        existing.setOwnerUsername(OWNER);
        existing.setName("bulbasaur");
        existing.setLocalizedName("Bulbasaur");
        existing.setRegion("Kanto");
        existing.setInternalTag("starter");

        when(pokemonRepository.findByIdForOwner(1L, OWNER)).thenReturn(Optional.of(existing));
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pokemon updated = service.updateLocal(
                OWNER,
                1L,
                new UpdateLocalPokemonRequest("Bulbasaur LATAM", "Johto", "priority")
        );

        assertThat(updated.getLocalizedName()).isEqualTo("Bulbasaur LATAM");
        assertThat(updated.getRegion()).isEqualTo("Johto");
        assertThat(updated.getInternalTag()).isEqualTo("priority");
    }

    @Test
    void updateLocal_throwsWhenRequestNull() {
        assertThatThrownBy(() -> service.updateLocal(OWNER, 1L, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Request body is required");
    }

    @Test
    void updateLocal_throwsNotFoundWhenMissing() {
        when(pokemonRepository.findByIdForOwner(99L, OWNER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateLocal(
                OWNER,
                99L,
                new UpdateLocalPokemonRequest("Name", "Region", "Tag")
        )).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteLocal_removesExistingRecord() {
        when(pokemonRepository.existsByIdForOwner(7L, OWNER)).thenReturn(true);

        service.deleteLocal(OWNER, 7L);

        verify(pokemonRepository).deleteByIdForOwner(7L, OWNER);
    }

    @Test
    void deleteLocal_throwsWhenMissing() {
        when(pokemonRepository.existsByIdForOwner(42L, OWNER)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteLocal(OWNER, 42L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(pokemonRepository, never()).deleteByIdForOwner(eq(42L), eq(OWNER));
    }

    @Test
    void findAllLocal_returnsRepositoryResults() {
        Pokemon pokemon = new Pokemon();
        pokemon.setName("charmander");
        when(pokemonRepository.findAllByOwner(OWNER)).thenReturn(List.of(pokemon));

        assertThat(service.findAllLocal(OWNER)).hasSize(1);
        verify(pokemonRepository).findAllByOwner(OWNER);
    }

    @Test
    void findById_throwsWhenMissing() {
        when(pokemonRepository.findByIdForOwner(5L, OWNER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(OWNER, 5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void syncFromPokeApi_savesMappedRemoteFields() {
        Pokemon remote = new Pokemon();
        remote.setPokeApiId(4);
        remote.setName("charmander");
        remote.setSpriteUrl("sprite.png");
        remote.setDescription("Lizard Pokemon");
        remote.setEvolutionLine(List.of("charmander", "charmeleon"));

        when(pokeApiPort.getPokemonDetails("charmander")).thenReturn(remote);
        when(pokemonRepository.findByPokeApiIdForOwner(4, OWNER)).thenReturn(Optional.empty());
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.syncFromPokeApi(OWNER, "charmander");

        ArgumentCaptor<Pokemon> captor = ArgumentCaptor.forClass(Pokemon.class);
        verify(pokemonRepository).save(captor.capture());
        assertThat(captor.getValue().getOwnerUsername()).isEqualTo(OWNER);
        assertThat(captor.getValue().getSpriteUrl()).isEqualTo("sprite.png");
        assertThat(captor.getValue().getDescription()).isEqualTo("Lizard Pokemon");
        assertThat(captor.getValue().getEvolutionLine()).containsExactly("charmander", "charmeleon");
    }
}
