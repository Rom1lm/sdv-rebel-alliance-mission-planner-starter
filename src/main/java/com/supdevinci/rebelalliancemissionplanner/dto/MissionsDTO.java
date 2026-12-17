package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;

public record MissionsDTO(List<MissionDTO> missions, int total) {

    public static MissionsDTO from(List<Mission> missions) {
        List<MissionDTO> dtos = missions.stream().map(MissionDTO::from).toList();
        return new MissionsDTO(dtos, dtos.size());
    }
}
