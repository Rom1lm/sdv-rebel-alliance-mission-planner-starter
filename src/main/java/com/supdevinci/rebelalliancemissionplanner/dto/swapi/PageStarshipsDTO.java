package com.supdevinci.rebelalliancemissionplanner.dto.swapi;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.ArrayList;
import java.util.List;

public record PageStarshipsDTO(String next, List<StarshipDTO> results) {

    public List<Vaisseau> versVaisseaux() {
        List<Vaisseau> vaisseaux = new ArrayList<>();
        for (StarshipDTO dto : results) {
            try {
                vaisseaux.add(dto.versVaisseau());
            } catch (Exception e) {
                // données inutilisables ("n/a", "unknown"...) → vaisseau ignoré
            }
        }
        return vaisseaux;
    }
}
