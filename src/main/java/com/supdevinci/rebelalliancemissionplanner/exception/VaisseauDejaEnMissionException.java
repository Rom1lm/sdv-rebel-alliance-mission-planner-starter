package com.supdevinci.rebelalliancemissionplanner.exception;

public class VaisseauDejaEnMissionException extends MissionPlannerException {

    public VaisseauDejaEnMissionException(String nomVaisseau, String nomMission) {
        super("Le vaisseau " + nomVaisseau + " est déjà engagé sur la mission " + nomMission);
    }
}
