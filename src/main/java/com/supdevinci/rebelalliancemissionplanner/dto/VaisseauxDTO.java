package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.List;

public record VaisseauxDTO(List<VaisseauDTO> vaisseaux, int total) {

    public static VaisseauxDTO from(List<Vaisseau> vaisseaux) {
        List<VaisseauDTO> dtos = vaisseaux.stream().map(VaisseauDTO::from).toList();
        return new VaisseauxDTO(dtos, dtos.size());
    }
}
