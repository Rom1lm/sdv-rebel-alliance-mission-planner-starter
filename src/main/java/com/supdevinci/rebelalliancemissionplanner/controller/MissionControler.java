package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionsDTO;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/missions")
public class MissionControler {
    private final MissionService missionService;

    public MissionControler(MissionService missionService){
        this.missionService = missionService;
    }

    @GetMapping
    public MissionsDTO lister(){
        return MissionsDTO.from(missionService.listerMissions());
    }

    @GetMapping("/{id}")
    public MissionDTO consulter(@PathVariable UUID id){
        return MissionDTO.from(missionService.trouverMission(id));
    }

    @PostMapping
    public ResponseEntity<MissionDTO> creer(@Valid @RequestBody CreerMissionDTO creationMission){
        Mission mission = missionService.creerMission(
                creationMission.nom(),
                creationMission.planeteId(),
                creationMission.vaisseauId(),
                creationMission.equipageIds()
        );
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(mission.id())
                .toUri();
        return ResponseEntity.created(adresse).body(MissionDTO.from(mission));
    }

    @PostMapping("/{id}/terminer")
    public MissionDTO terminee(@PathVariable UUID id){
        return MissionDTO.from(missionService.terminerMission(id));
    }
}
