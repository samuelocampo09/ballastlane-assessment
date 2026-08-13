package com.ballastlane.pokemon.infrastructure.client;

import com.ballastlane.pokemon.domain.exception.ResourceNotFoundException;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.PokemonStat;
import com.ballastlane.pokemon.domain.model.PokemonSuggestion;
import com.ballastlane.pokemon.domain.port.PokeApiPort;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class PokeApiClient implements PokeApiPort {

    private final WebClient webClient;
    private volatile List<PokemonSuggestion> nameIndex;

    public PokeApiClient(
            WebClient.Builder webClientBuilder,
            @Value("${pokeapi.base-url}") String baseUrl
    ) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    @Override
    @Cacheable(cacheNames = "pokemonList", key = "#offset + '-' + #limit")
    public List<Pokemon> listPokemon(int offset, int limit) {
        JsonNode response = webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/pokemon")
                        .queryParam("offset", offset)
                        .queryParam("limit", limit)
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null || !response.has("results")) {
            return List.of();
        }

        List<Pokemon> pokemonList = new ArrayList<>();
        for (JsonNode item : response.get("results")) {
            String name = item.get("name").asText();
            Pokemon summary = getPokemonSummary(name);
            pokemonList.add(summary);
        }
        return pokemonList;
    }

    @Override
    @Cacheable(cacheNames = "pokemonDetails", key = "#nameOrId.toLowerCase()")
    public Pokemon getPokemonDetails(String nameOrId) {
        try {
            JsonNode pokemonNode = fetch("/pokemon/" + nameOrId.toLowerCase());
            Pokemon pokemon = mapPokemon(pokemonNode);

            JsonNode speciesNode = fetch(pokemonNode.get("species").get("url").asText().replace("https://pokeapi.co/api/v2", ""));
            pokemon.setDescription(extractEnglishDescription(speciesNode));

            if (speciesNode.has("evolution_chain") && !speciesNode.get("evolution_chain").isNull()) {
                String evolutionUrl = speciesNode.get("evolution_chain").get("url").asText()
                        .replace("https://pokeapi.co/api/v2", "");
                JsonNode evolutionNode = fetch(evolutionUrl);
                pokemon.setEvolutionLine(extractEvolutionLine(evolutionNode.get("chain")));
            }

            return pokemon;
        } catch (WebClientResponseException.NotFound ex) {
            throw new ResourceNotFoundException("Pokemon not found: " + nameOrId);
        }
    }

    @Override
    @Cacheable(cacheNames = "pokemonCount")
    public int countPokemon() {
        JsonNode response = fetch("/pokemon?limit=1");
        return response.get("count").asInt();
    }

    @Override
    public List<PokemonSuggestion> suggestPokemon(String query, int limit) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (needle.isBlank() || limit <= 0) {
            return List.of();
        }

        int safeLimit = Math.min(limit, 20);
        return loadNameIndex().stream()
                .filter(entry -> matchesSuggestion(entry, needle))
                .sorted(suggestionComparator(needle))
                .limit(safeLimit)
                .toList();
    }

    private List<PokemonSuggestion> loadNameIndex() {
        List<PokemonSuggestion> cached = nameIndex;
        if (cached != null) {
            return cached;
        }
        synchronized (this) {
            if (nameIndex != null) {
                return nameIndex;
            }
            int total = Math.max(countPokemon(), 1);
            JsonNode response = fetch("/pokemon?limit=" + total + "&offset=0");
            if (response == null || !response.has("results")) {
                nameIndex = List.of();
                return nameIndex;
            }

            List<PokemonSuggestion> names = new ArrayList<>();
            for (JsonNode item : response.get("results")) {
                String name = item.get("name").asText();
                Integer id = extractIdFromUrl(item.path("url").asText(null));
                names.add(new PokemonSuggestion(id, name));
            }
            nameIndex = List.copyOf(names);
            return nameIndex;
        }
    }

    private boolean matchesSuggestion(PokemonSuggestion entry, String needle) {
        String name = entry.name().toLowerCase(Locale.ROOT);
        if (name.contains(needle) || name.startsWith(needle)) {
            return true;
        }
        return entry.pokeApiId() != null && String.valueOf(entry.pokeApiId()).startsWith(needle);
    }

    private Comparator<PokemonSuggestion> suggestionComparator(String needle) {
        return (left, right) -> {
            String leftName = left.name().toLowerCase(Locale.ROOT);
            String rightName = right.name().toLowerCase(Locale.ROOT);
            boolean leftStarts = leftName.startsWith(needle)
                    || (left.pokeApiId() != null && String.valueOf(left.pokeApiId()).startsWith(needle));
            boolean rightStarts = rightName.startsWith(needle)
                    || (right.pokeApiId() != null && String.valueOf(right.pokeApiId()).startsWith(needle));
            if (leftStarts != rightStarts) {
                return leftStarts ? -1 : 1;
            }
            return leftName.compareTo(rightName);
        };
    }

    private Integer extractIdFromUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        String trimmed = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        int slash = trimmed.lastIndexOf('/');
        if (slash < 0 || slash == trimmed.length() - 1) {
            return null;
        }
        try {
            return Integer.parseInt(trimmed.substring(slash + 1));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Pokemon getPokemonSummary(String name) {
        JsonNode pokemonNode = fetch("/pokemon/" + name);
        return mapPokemon(pokemonNode);
    }

    private Pokemon mapPokemon(JsonNode pokemonNode) {
        Pokemon pokemon = new Pokemon();
        pokemon.setPokeApiId(pokemonNode.get("id").asInt());
        pokemon.setName(pokemonNode.get("name").asText());
        pokemon.setMass(pokemonNode.get("weight").asDouble() / 10.0);

        JsonNode sprites = pokemonNode.get("sprites");
        pokemon.setSpriteUrl(sprites.path("front_default").asText(null));
        String artwork = sprites.path("other").path("official-artwork").path("front_default").asText(null);
        pokemon.setImageUrl(artwork != null ? artwork : pokemon.getSpriteUrl());

        List<String> categories = new ArrayList<>();
        pokemonNode.get("types").forEach(typeNode ->
                categories.add(typeNode.get("type").get("name").asText()));
        pokemon.setCategories(categories);

        List<String> skills = new ArrayList<>();
        pokemonNode.get("abilities").forEach(abilityNode ->
                skills.add(abilityNode.get("ability").get("name").asText()));
        pokemon.setSkills(skills);

        List<PokemonStat> stats = new ArrayList<>();
        pokemonNode.get("stats").forEach(statNode ->
                stats.add(new PokemonStat(
                        statNode.get("stat").get("name").asText(),
                        statNode.get("base_stat").asInt()
                )));
        pokemon.setStats(stats);

        return pokemon;
    }

    private String extractEnglishDescription(JsonNode speciesNode) {
        for (JsonNode entry : speciesNode.get("flavor_text_entries")) {
            if ("en".equals(entry.get("language").get("name").asText())) {
                return entry.get("flavor_text").asText().replace("\n", " ").replace("\f", " ").trim();
            }
        }
        return "No description available.";
    }

    private List<String> extractEvolutionLine(JsonNode chainNode) {
        List<String> line = new ArrayList<>();
        collectEvolutions(chainNode, line);
        return line;
    }

    private void collectEvolutions(JsonNode node, List<String> line) {
        if (node == null || node.isNull()) {
            return;
        }
        line.add(node.get("species").get("name").asText());
        for (JsonNode evolvesTo : node.get("evolves_to")) {
            collectEvolutions(evolvesTo, line);
        }
    }

    private JsonNode fetch(String path) {
        String normalized = path.startsWith("http")
                ? path.replace("https://pokeapi.co/api/v2", "")
                : path;
        return webClient.get()
                .uri(normalized)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }
}
