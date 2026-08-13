package com.ballastlane.pokemon.domain.model;

import java.util.Objects;

public class PokemonStat {

    private String name;
    private int baseStat;

    public PokemonStat() {
    }

    public PokemonStat(String name, int baseStat) {
        this.name = name;
        this.baseStat = baseStat;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getBaseStat() {
        return baseStat;
    }

    public void setBaseStat(int baseStat) {
        this.baseStat = baseStat;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PokemonStat that)) {
            return false;
        }
        return baseStat == that.baseStat && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, baseStat);
    }
}
