package com.clinicmanager.exception;

public class MedicalNoteLockedException extends RuntimeException {
    public MedicalNoteLockedException(String message) {
        super(message);
    }
}
