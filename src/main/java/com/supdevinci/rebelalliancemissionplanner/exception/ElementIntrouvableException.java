package com.supdevinci.rebelalliancemissionplanner.exception;

public class ElementIntrouvableException extends MissionPlannerException {

    public ElementIntrouvableException(String typeElement, Object id) {
        super(typeElement + " introuvable dans le catalogue : id " + id);
    }

}
