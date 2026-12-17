package com.supdevinci.rebelalliancemissionplanner.exception;

public class TropDeMissionsEnCoursException extends MissionPlannerException {
  public TropDeMissionsEnCoursException(long enCours, int maximum) {
    super("Limite atteinte : " + maximum + " missions en cours au maximum ("
            + enCours + " en cours actuellement). Terminez une mission avant d'en créer une nouvelle.");
  }
}