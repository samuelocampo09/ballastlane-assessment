package com.ballastlane.pokemon.infrastructure.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "pokemon",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_pokemon_owner_pokeapi",
                columnNames = {"owner_username", "poke_api_id"}
        )
)
public class PokemonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_username", nullable = false, length = 50)
    private String ownerUsername;

    @Column(name = "poke_api_id", nullable = false)
    private Integer pokeApiId;

    @Column(nullable = false, length = 100)
    private String name;

    private String spriteUrl;
    private String imageUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pokemon_categories", joinColumns = @JoinColumn(name = "pokemon_id"))
    @Column(name = "category")
    private List<String> categories = new ArrayList<>();

    private Double mass;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pokemon_skills", joinColumns = @JoinColumn(name = "pokemon_id"))
    @Column(name = "skill")
    private List<String> skills = new ArrayList<>();

    @Column(length = 4000)
    private String statsJson;

    @Column(length = 4000)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pokemon_evolution", joinColumns = @JoinColumn(name = "pokemon_id"))
    @Column(name = "evolution_name")
    private List<String> evolutionLine = new ArrayList<>();

    @Column(length = 100)
    private String localizedName;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String internalTag;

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
        this.categories = categories;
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
        this.skills = skills;
    }

    public String getStatsJson() {
        return statsJson;
    }

    public void setStatsJson(String statsJson) {
        this.statsJson = statsJson;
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
        this.evolutionLine = evolutionLine;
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
}
