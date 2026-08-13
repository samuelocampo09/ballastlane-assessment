package com.ballastlane.pokemon.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Pokemon {

    private Long id;
    private String ownerUsername;
    private Integer pokeApiId;
    private String name;
    private String spriteUrl;
    private String imageUrl;
    private List<String> categories = new ArrayList<>();
    private Double mass;
    private List<String> skills = new ArrayList<>();
    private List<PokemonStat> stats = new ArrayList<>();
    private String description;
    private List<String> evolutionLine = new ArrayList<>();
    private String localizedName;
    private String region;
    private String internalTag;

    public Pokemon() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public Integer getPokeApiId() {
        return pokeApiId;
    }

    public void setPokeApiId(Integer pokeApiId) {
        this.pokeApiId = pokeApiId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpriteUrl() {
        return spriteUrl;
    }

    public void setSpriteUrl(String spriteUrl) {
        this.spriteUrl = spriteUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories != null ? categories : new ArrayList<>();
    }

    public Double getMass() {
        return mass;
    }

    public void setMass(Double mass) {
        this.mass = mass;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills != null ? skills : new ArrayList<>();
    }

    public List<PokemonStat> getStats() {
        return stats;
    }

    public void setStats(List<PokemonStat> stats) {
        this.stats = stats != null ? stats : new ArrayList<>();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getEvolutionLine() {
        return evolutionLine;
    }

    public void setEvolutionLine(List<String> evolutionLine) {
        this.evolutionLine = evolutionLine != null ? evolutionLine : new ArrayList<>();
    }

    public String getLocalizedName() {
        return localizedName;
    }

    public void setLocalizedName(String localizedName) {
        this.localizedName = localizedName;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getInternalTag() {
        return internalTag;
    }

    public void setInternalTag(String internalTag) {
        this.internalTag = internalTag;
    }

    public void applyLocalUpdates(String localizedName, String region, String internalTag) {
        if (localizedName != null) {
            this.localizedName = localizedName.trim();
        }
        if (region != null) {
            this.region = region.trim();
        }
        if (internalTag != null) {
            this.internalTag = internalTag.trim();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pokemon pokemon)) {
            return false;
        }
        return Objects.equals(pokeApiId, pokemon.pokeApiId)
                && Objects.equals(ownerUsername, pokemon.ownerUsername);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ownerUsername, pokeApiId);
    }
}
