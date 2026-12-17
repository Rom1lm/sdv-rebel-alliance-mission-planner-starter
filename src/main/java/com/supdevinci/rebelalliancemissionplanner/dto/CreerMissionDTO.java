package com.supdevinci.rebelalliancemissionplanner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreerMissionDTO(
        @NotBlank String nom,
        @Positive int planeteId,
        @Positive int vaisseauId,
        @NotEmpty List<@NotNull Integer> equipageIds) {
}
