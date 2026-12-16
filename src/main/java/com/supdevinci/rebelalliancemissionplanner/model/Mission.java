package com.supdevinci.rebelalliancemissionplanner.model;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Mission (UUID id, String nom, Planete planete, Vaisseau vaisseau, List<Personnage> personnages){
    public Mission {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de la mission est obligatoire");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la mission " + id + " est obligatoire");
        }
        if (planete == null) {
            throw new IllegalArgumentException("La mission " + nom + " doit avoir une planète cible");
        }
        if (vaisseau == null) {
            throw new IllegalArgumentException("La mission " + nom + " doit avoir un vaisseau");
        }
        if (personnages == null || personnages.isEmpty()) {
            throw new IllegalArgumentException("La mission " + nom + " doit avoir au moins un membre d'équipage");
        }
        // pas de contains(null) : il lève une NullPointerException sur les listes immuables (List.of)
        if (personnages.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("L'équipage de la mission " + nom + " contient un membre vide");
        }
        
        personnages = List.copyOf(personnages);
    }
}
