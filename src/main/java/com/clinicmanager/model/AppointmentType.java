package com.clinicmanager.model;

public enum AppointmentType {
    CONSULTATION("Consultation"),
    FOLLOW_UP("Suivi"),
    URGENT("Urgent");

    private final String label;

    AppointmentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
