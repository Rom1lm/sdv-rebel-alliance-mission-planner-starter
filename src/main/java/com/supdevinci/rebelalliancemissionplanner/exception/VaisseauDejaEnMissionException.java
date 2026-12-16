package com.supdevinci.rebelalliancemissionplanner.exception;

public class VaisseauDejaEnMissionException extends MissionPlannerException {

    public VaisseauDejaEnMissionException(String nomVaisseau, int idVaisseau ) {
        super("Le vaisseau " + nomVaisseau + " est déjà engagé sur la mission " + idVaisseau );
    }
}
