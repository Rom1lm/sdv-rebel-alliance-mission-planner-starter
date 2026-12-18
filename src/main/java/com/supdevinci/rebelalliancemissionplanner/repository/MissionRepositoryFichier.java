package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Repository
@ConditionalOnProperty(name = "stockage.type", havingValue = "fichier")
public class MissionRepositoryFichier implements MissionRepository{

    private record Missions(List<Mission> missions) { }

    private final Path chemin;
    private final JsonMapper mapper;
    public MissionRepositoryFichier(@Value("${stockage.chemin}") Path fichier, JsonMapper mapper) {
        this.chemin = fichier;
        this.mapper = mapper;
    }

    @Override
    public List<Mission> findAll() {
        if (!Files.exists(chemin)) {
            return List.of();
        }
        try {
            String texte = Files.readString(chemin);
            return mapper.readValue(texte, Missions.class).missions();
        } catch (IOException | JacksonException e) {
            throw new IllegalStateException("Lecture impossible : " + chemin.toAbsolutePath(), e);
        }
    }


    @Override
    public Optional<Mission> findById(UUID id) {
        return findAll().stream()
                .filter(mission -> mission.id().equals(id))
                .findFirst();
    }

    @Override
    public Mission save(Mission mission) {
        List<Mission> missions = new ArrayList<>(findAll());     // lire toutes les missions
        missions.removeIf(m -> m.id().equals(mission.id()));    // enlever l'ancienne version
        missions.add(mission);                                   // ajouter la nouvelle
        try {
            Files.createDirectories(chemin.toAbsolutePath().getParent());
            String json = mapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(new Missions(missions));   
            Files.writeString(chemin, json);
        } catch (IOException | JacksonException e) {
            throw new IllegalStateException("Écriture impossible : " + chemin.toAbsolutePath(), e);
        }
        return mission;
    }



}
