package com.supdevinci.rebelalliancemissionplanner.exception;

public class EquipageTropNombreuxException extends MissionPlannerException {

    public EquipageTropNombreuxException(String nomVaisseau, int tailleEquipage, int maximum) {
        super("Équipage trop nombreux pour le vaisseau " + nomVaisseau
                + " : " + tailleEquipage + " personnes, maximum " + maximum
                + " (1 pilote + " + (maximum - 1) + " passagers)");
    }
}
