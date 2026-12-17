package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.PlaneteDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDTO;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import com.supdevinci.rebelalliancemissionplanner.service.CatalogueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/catalogue")
public class CatalogueControler {
    private final CatalogueService catalogueService;

    public CatalogueControler(CatalogueService catalogueService){
        this.catalogueService = catalogueService;
    }

    @GetMapping
    public List<PlaneteDTO> lister(){
        return PlaneteDTO.from(catalogueService.listerPlanetes());
    }

    @GetMapping
    public List<VaisseauDTO> lister(){
        return VaisseauDTO.from(catalogueService.listerVaisseaux());
    }
    @GetMapping
    public List<PersonnageDTO> lister(){
        return PlaneteDTO.from(catalogueService.listerPersonnages());
    }
}