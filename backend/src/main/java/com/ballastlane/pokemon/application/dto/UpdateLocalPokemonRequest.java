package com.ballastlane.pokemon.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateLocalPokemonRequest(
        @NotBlank(message = "localizedName is required")
        @Size(max = 100, message = "localizedName must be at most 100 characters")
        String localizedName,

        @NotBlank(message = "region is required")
        @Size(max = 100, message = "region must be at most 100 characters")
        String region,

        @NotBlank(message = "internalTag is required")
        @Size(max = 100, message = "internalTag must be at most 100 characters")
        String internalTag
) {
}
