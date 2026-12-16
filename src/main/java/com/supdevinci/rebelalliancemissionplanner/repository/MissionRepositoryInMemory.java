package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MissionRepositoryInMemory implements MissionRepository{
    @Override
    public List<Mission> findAll() {
        return List.of();
    }

    @Override
    public Optional<Mission> findById(int id) {
        return Optional.empty();
    }
}
