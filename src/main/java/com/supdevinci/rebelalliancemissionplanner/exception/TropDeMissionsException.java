package com.supdevinci.rebelalliancemissionplanner.exception;

public class TropDeMissionsException extends MissionPlannerException {
  public TropDeMissionsException(int maximum) {
    super("Limite atteinte : " + maximum );
  }
}