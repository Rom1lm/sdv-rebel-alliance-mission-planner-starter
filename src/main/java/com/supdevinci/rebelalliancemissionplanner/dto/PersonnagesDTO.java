package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

import java.util.List;

public record PersonnagesDTO(List<PersonnageDTO> personnages, int total) {

    public static PersonnagesDTO from(List<Personnage> personnages) {
        List<PersonnageDTO> dtos = personnages.stream().map(PersonnageDTO::from).toList();
        return new PersonnagesDTO(dtos, dtos.size());
    }
}
