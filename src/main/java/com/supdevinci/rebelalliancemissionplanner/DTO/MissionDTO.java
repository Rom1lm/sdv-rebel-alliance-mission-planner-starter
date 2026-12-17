package com.supdevinci.rebelalliancemissionplanner.DTO;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;
import java.util.UUID;

public record MissionDTO(UUID id, String nom, Reference planete, Reference vaisseau, List<Reference> equipage) {


}
