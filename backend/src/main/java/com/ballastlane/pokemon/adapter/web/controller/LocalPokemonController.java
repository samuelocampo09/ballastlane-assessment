package com.ballastlane.pokemon.adapter.web.controller;

import com.ballastlane.pokemon.application.dto.UpdateLocalPokemonRequest;
import com.ballastlane.pokemon.application.service.LocalPokemonService;
import com.ballastlane.pokemon.domain.model.Pokemon;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/local/pokemon")
public class LocalPokemonController {

    private final LocalPokemonService localPokemonService;

    public LocalPokemonController(LocalPokemonService localPokemonService) {
        this.localPokemonService = localPokemonService;
    }

    @GetMapping
    public List<Pokemon> findAll(Authentication authentication) {
        return localPokemonService.findAllLocal(username(authentication));
    }

    @GetMapping("/{id}")
    public Pokemon findById(Authentication authentication, @PathVariable Long id) {
        return localPokemonService.findById(username(authentication), id);
    }

    @PostMapping("/sync/{nameOrId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Pokemon sync(Authentication authentication, @PathVariable String nameOrId) {
        return localPokemonService.syncFromPokeApi(username(authentication), nameOrId);
    }

    @PutMapping("/{id}")
    public Pokemon update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateLocalPokemonRequest request
    ) {
        return localPokemonService.updateLocal(username(authentication), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        localPokemonService.deleteLocal(username(authentication), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pokemon createFromBody(
            Authentication authentication,
            @RequestBody Map<String, String> body
    ) {
        if (body == null) {
            throw new com.ballastlane.pokemon.domain.exception.BusinessException("Request body is required");
        }
        String nameOrId = body.get("nameOrId");
        if (nameOrId == null || nameOrId.isBlank()) {
            nameOrId = body.get("name");
        }
        if (nameOrId == null || nameOrId.isBlank()) {
            throw new com.ballastlane.pokemon.domain.exception.BusinessException("nameOrId is required");
        }
        return localPokemonService.syncFromPokeApi(username(authentication), nameOrId);
    }

    private String username(Authentication authentication) {
        return authentication == null ? null : authentication.getName();
    }
}
