package com.clinicmanager.model;

public enum AppointmentStatus {
    PLANNED("Planifié"),
    DONE("Terminé"),
    CANCELED("Annulé");

    private final String label;

    AppointmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
