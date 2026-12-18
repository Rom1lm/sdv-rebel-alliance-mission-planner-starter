package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@ConditionalOnProperty(name = "stockage.type", havingValue = "memoire", matchIfMissing = true)
public class MissionRepositoryInMemory implements MissionRepository {

    private final Map<UUID, Mission> missions = new ConcurrentHashMap<>();

    @Override
    public List<Mission> findAll() {
        return List.copyOf(new ArrayList<>(missions.values()));
    }

    @Override
    public Optional<Mission> findById(UUID id) {
        return Optional.ofNullable(missions.get(id));
    }

    @Override
    public Mission save(Mission mission) {
        missions.put(mission.id(), mission);
        return mission;
    }
}
