package com.supdevinci.rebelalliancemissionplanner.dto;

import java.util.List;

public record CreerMissionDTO(String nom, int planeteId, int vaisseauId, List<Integer> equipageIds) {
}
