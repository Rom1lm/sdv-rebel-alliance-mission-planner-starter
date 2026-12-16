package com.supdevinci.rebelalliancemissionplanner.exception;

public class ElementIntrouvableException extends MissionPlannerException {

    public ElementIntrouvableException(String typeElement, int id) {
        super(typeElement + " introuvable dans les fichiers : id " + id);
    }
}
