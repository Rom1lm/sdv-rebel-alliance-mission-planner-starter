package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.*;
import com.supdevinci.rebelalliancemissionplanner.service.CatalogueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/catalogue")
public class CatalogueControler {
    private final CatalogueService catalogueService;

    public CatalogueControler(CatalogueService catalogueService){
        this.catalogueService = catalogueService;
    }

    @GetMapping("/planetes")
    public PlanetesDTO listerPlanetes(){
        return PlanetesDTO.from(catalogueService.listerPlanetes());
    }

    @GetMapping("/vaisseaux")
    public VaisseauxDTO listerVaisseaux(){
        return VaisseauxDTO.from(catalogueService.listerVaisseaux());
    }
    @GetMapping("/personnages")
    public PersonnagesDTO listerPersonnages(){
        return PersonnagesDTO.from(catalogueService.listerPersonnages());
    }


}