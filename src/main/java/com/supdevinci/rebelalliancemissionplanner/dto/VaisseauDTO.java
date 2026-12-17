package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public record VaisseauDTO(int id, String nom, int capacitePassagers) {

    public static VaisseauDTO from(Vaisseau vaisseau) {
        return new VaisseauDTO(vaisseau.id(), vaisseau.nom(), vaisseau.capacitePassagers());
    }
}
