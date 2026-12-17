package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

public record PersonnageDTO(int id, String nom) {

    public static PersonnageDTO from(Personnage personnage) {
        return new PersonnageDTO(personnage.id(), personnage.nom());
    }
}
