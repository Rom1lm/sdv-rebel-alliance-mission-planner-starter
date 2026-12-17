package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;

public record PlaneteDTO(int id, String nom) {

    public static PlaneteDTO from(Planete planete) {
        return new PlaneteDTO(planete.id(), planete.nom());
    }
}
