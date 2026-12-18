package com.supdevinci.rebelalliancemissionplanner.dto.swapi;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public record StarshipDTO(String name, String passengers, String url) {

    public Vaisseau versVaisseau() {
        String[] morceaux = url.split("/");
        int id = Integer.parseInt(morceaux[morceaux.length - 1]);
        int capacite = Integer.parseInt(passengers);
        return new Vaisseau(id, name, capacite);
    }
}
