package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEnMissionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionnaireExceptions {

    @ExceptionHandler(ElementIntrouvableException.class)
    public ProblemDetail introuvable(ElementIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(EquipageTropNombreuxException.class)
    public ProblemDetail equipageTropNombreux(EquipageTropNombreuxException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }

    @ExceptionHandler(VaisseauDejaEnMissionException.class)
    public ProblemDetail vaisseauDejaEnMission(VaisseauDejaEnMissionException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
