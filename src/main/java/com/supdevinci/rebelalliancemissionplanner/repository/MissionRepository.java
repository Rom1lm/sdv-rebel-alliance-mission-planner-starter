package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MissionRepository {


    List<Mission> findAll() throws IOException;

    Optional<Mission> findById(UUID id);

    Mission save(Mission mission);
}
