package com.ballastlane.pokemon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PokemonTest {

    @Test
    void applyLocalUpdates_trimsProvidedFields() {
        Pokemon pokemon = new Pokemon();
        pokemon.setLocalizedName("Old");
        pokemon.setRegion("Kanto");
        pokemon.setInternalTag("synced");

        pokemon.applyLocalUpdates("  New Name  ", "  Johto ", " priority ");

        assertThat(pokemon.getLocalizedName()).isEqualTo("New Name");
        assertThat(pokemon.getRegion()).isEqualTo("Johto");
        assertThat(pokemon.getInternalTag()).isEqualTo("priority");
    }

    @Test
    void applyLocalUpdates_ignoresNullFields() {
        Pokemon pokemon = new Pokemon();
        pokemon.setLocalizedName("Keep");
        pokemon.setRegion("Kanto");
        pokemon.setInternalTag("synced");

        pokemon.applyLocalUpdates(null, "Johto", null);

        assertThat(pokemon.getLocalizedName()).isEqualTo("Keep");
        assertThat(pokemon.getRegion()).isEqualTo("Johto");
        assertThat(pokemon.getInternalTag()).isEqualTo("synced");
    }

    @Test
    void equals_usesOwnerAndPokeApiId() {
        Pokemon left = new Pokemon();
        left.setOwnerUsername("alice");
        left.setPokeApiId(25);
        left.setName("pikachu");

        Pokemon right = new Pokemon();
        right.setOwnerUsername("alice");
        right.setPokeApiId(25);
        right.setName("other");

        Pokemon differentOwner = new Pokemon();
        differentOwner.setOwnerUsername("bob");
        differentOwner.setPokeApiId(25);

        assertThat(left).isEqualTo(right);
        assertThat(left.hashCode()).isEqualTo(right.hashCode());
        assertThat(left).isNotEqualTo(differentOwner);
    }
}
