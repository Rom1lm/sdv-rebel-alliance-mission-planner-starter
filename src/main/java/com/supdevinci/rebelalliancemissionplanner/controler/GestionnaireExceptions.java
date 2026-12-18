package com.supdevinci.rebelalliancemissionplanner.controler;

import com.supdevinci.rebelalliancemissionplanner.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GestionnaireExceptions extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GestionnaireExceptions.class);

    @ExceptionHandler(ElementIntrouvableException.class)
    public ProblemDetail introuvable(ElementIntrouvableException e) {
        return refuser(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(EquipageTropNombreuxException.class)
    public ProblemDetail equipageTropNombreux(EquipageTropNombreuxException e) {
        return refuser(HttpStatus.UNPROCESSABLE_CONTENT, e);
    }

    @ExceptionHandler(VaisseauDejaEnMissionException.class)
    public ProblemDetail vaisseauDejaEnMission(VaisseauDejaEnMissionException e) {
        return refuser(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(SwapiIndisponibleException.class)
    public ProblemDetail swapiIndisponible(SwapiIndisponibleException e) {
        LOG.warn("Catalogue des vaisseaux indisponible", e);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Le catalogue des vaisseaux est momentanément indisponible");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail erreurInattendue(Exception e) {
        LOG.error("Erreur inattendue", e);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue");
    }

    private ProblemDetail refuser(HttpStatus statut, Exception e) {
        LOG.warn("Requête refusée ({}) : {}", statut.value(), e.getMessage());
        return ProblemDetail.forStatusAndDetail(statut, e.getMessage());
    }

    @ExceptionHandler(MissionDejaTermineeException.class)
    public ProblemDetail missionDejaTerminee(MissionDejaTermineeException e){
        return refuser(HttpStatus.CONFLICT, e);
    }
    @ExceptionHandler(TropDeMissionsException.class)
    public ProblemDetail tropDeMissions(TropDeMissionsException e) {
        return refuser(HttpStatus.CONFLICT, e);
    }
}
