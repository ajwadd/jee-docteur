package com.clinicmanager.model;

public enum Gender {
    MALE("Masculin"),
    FEMALE("Féminin"),
    OTHER("Autre");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
