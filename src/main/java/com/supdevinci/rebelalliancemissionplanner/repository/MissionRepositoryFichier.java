package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class MissionRepositoryFichier implements MissionRepository{


    private final Path chemin;
    private final JsonMapper mapper;
    public MissionRepositoryFichier(@Value("${stockage.chemin}") Path fichier, JsonMapper mapper) {
        this.chemin = fichier;
        this.mapper = mapper;
    }

    @Override
    public List<Mission> findAll(){

        try {
        String missions = Files.readString(chemin);
        mapper.readValue(chemin, Mission.class);

        }catch (IOException e){

        }
        return ;
    }

    @Override
    public Optional<Mission> findById(UUID id) {

    }

    @Override
    public Mission save(Mission mission) {
        try {
            Files.createDirectories(chemin.toAbsolutePath().getParent());
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(mission);
            Files.writeString(chemin, json);
        } catch (IOException | JacksonException e) {
            throw new IllegalStateException("Écriture impossible : " + chemin.toAbsolutePath(), e);
        }
        return mission;
    }


}
