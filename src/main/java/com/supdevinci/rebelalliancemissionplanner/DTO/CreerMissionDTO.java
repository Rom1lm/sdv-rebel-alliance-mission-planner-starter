package com.supdevinci.rebelalliancemissionplanner.DTO;

public record CreerMissionDTO (String nom, int planeteId, int vaisseauId, List<Integer> equipageIds) {
}
