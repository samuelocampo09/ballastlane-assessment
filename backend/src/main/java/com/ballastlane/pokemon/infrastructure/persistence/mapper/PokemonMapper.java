package com.ballastlane.pokemon.infrastructure.persistence.mapper;

import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.PokemonStat;
import com.ballastlane.pokemon.infrastructure.persistence.entity.PokemonEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PokemonMapper {

    private final ObjectMapper objectMapper;

    public PokemonMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Pokemon toDomain(PokemonEntity entity) {
        Pokemon pokemon = new Pokemon();
        pokemon.setId(entity.getId());
        pokemon.setOwnerUsername(entity.getOwnerUsername());
        pokemon.setPokeApiId(entity.getPokeApiId());
        pokemon.setName(entity.getName());
        pokemon.setSpriteUrl(entity.getSpriteUrl());
        pokemon.setImageUrl(entity.getImageUrl());
        pokemon.setCategories(new ArrayList<>(entity.getCategories()));
        pokemon.setMass(entity.getMass());
        pokemon.setSkills(new ArrayList<>(entity.getSkills()));
        pokemon.setStats(deserializeStats(entity.getStatsJson()));
        pokemon.setDescription(entity.getDescription());
        pokemon.setEvolutionLine(new ArrayList<>(entity.getEvolutionLine()));
        pokemon.setLocalizedName(entity.getLocalizedName());
        pokemon.setRegion(entity.getRegion());
        pokemon.setInternalTag(entity.getInternalTag());
        return pokemon;
    }

    public PokemonEntity toEntity(Pokemon pokemon) {
        PokemonEntity entity = new PokemonEntity();
        entity.setId(pokemon.getId());
        entity.setOwnerUsername(pokemon.getOwnerUsername());
        entity.setPokeApiId(pokemon.getPokeApiId());
        entity.setName(pokemon.getName());
        entity.setSpriteUrl(pokemon.getSpriteUrl());
        entity.setImageUrl(pokemon.getImageUrl());
        entity.setCategories(new ArrayList<>(pokemon.getCategories()));
        entity.setMass(pokemon.getMass());
        entity.setSkills(new ArrayList<>(pokemon.getSkills()));
        entity.setStatsJson(serializeStats(pokemon.getStats()));
        entity.setDescription(pokemon.getDescription());
        entity.setEvolutionLine(new ArrayList<>(pokemon.getEvolutionLine()));
        entity.setLocalizedName(pokemon.getLocalizedName());
        entity.setRegion(pokemon.getRegion());
        entity.setInternalTag(pokemon.getInternalTag());
        return entity;
    }

    private String serializeStats(List<PokemonStat> stats) {
        try {
            return objectMapper.writeValueAsString(stats == null ? List.of() : stats);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize pokemon stats", e);
        }
    }

    private List<PokemonStat> deserializeStats(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to deserialize pokemon stats", e);
        }
    }
}
