package com.supdevinci.rebelalliancemissionplanner.service;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CatalogueService {
    private final VaisseauRepository vaisseauRepository;
    private final PlaneteRepository planeteRepository;
    private final PersonnageRepository personnageRepository;

    public CatalogueService(VaisseauRepository vaisseauRepository,
                            PlaneteRepository planeteRepository,
                            PersonnageRepository personnageRepository){
        this.vaisseauRepository = vaisseauRepository;
        this.planeteRepository = planeteRepository;
        this.personnageRepository = personnageRepository;
    }

    public List<Vaisseau> listerVaisseaux() {
        return vaisseauRepository.findAll();
    }
    public List<Planete> listerPlanetes() {return planeteRepository.findAll();}
    public List<Personnage> listerPersonnages() {return personnageRepository.findAll();}

    public Vaisseau trouverVaisseau(int id) {
        return vaisseauRepository.findById(id)
                .orElseThrow(() -> new ElementIntrouvableException("Vaisseau", id));
    }

    public Planete trouverPlanete(int id) {
        return planeteRepository.findById(id)
                .orElseThrow(() -> new ElementIntrouvableException("Planete", id));
    }

    public Personnage trouverPersonnage(int id) {
        return personnageRepository.findById(id)
                .orElseThrow(() -> new ElementIntrouvableException("Personnage", id));
    }
}
