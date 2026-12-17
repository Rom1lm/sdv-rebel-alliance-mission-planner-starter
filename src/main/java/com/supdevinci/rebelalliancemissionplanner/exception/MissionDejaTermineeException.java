package com.supdevinci.rebelalliancemissionplanner.exception;

public class MissionDejaTermineeException extends MissionPlannerException {
    public MissionDejaTermineeException(String nomMission) {
        super("La mission " + nomMission + " est déjà terminée");
    }
}