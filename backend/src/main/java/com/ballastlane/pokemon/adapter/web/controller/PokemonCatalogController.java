package com.ballastlane.pokemon.adapter.web.controller;

import com.ballastlane.pokemon.application.dto.PageResponse;
import com.ballastlane.pokemon.application.service.PokemonCatalogService;
import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.PokemonSuggestion;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pokemon")
public class PokemonCatalogController {

    private final PokemonCatalogService catalogService;

    public PokemonCatalogController(PokemonCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public PageResponse<Pokemon> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return catalogService.listPokemon(page, size);
    }

    @GetMapping("/suggestions")
    public List<PokemonSuggestion> suggestions(
            @RequestParam String q,
            @RequestParam(defaultValue = "8") int limit
    ) {
        return catalogService.suggestPokemon(q, limit);
    }

    @GetMapping("/{nameOrId}")
    public Pokemon details(@PathVariable String nameOrId) {
        return catalogService.getPokemonDetails(nameOrId);
    }
}
