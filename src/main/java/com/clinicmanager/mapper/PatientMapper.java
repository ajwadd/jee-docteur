package com.clinicmanager.mapper;

import com.clinicmanager.dto.PatientDTO;
import com.clinicmanager.model.Patient;

public class PatientMapper {

    public static PatientDTO toDTO(Patient patient) {
        if (patient == null) return null;
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        if (patient.getUser() != null) {
            dto.setUserId(patient.getUser().getId());
            dto.setEmail(patient.getUser().getEmail());
            dto.setActive(patient.getUser().isActive());
        }
        dto.setCin(patient.getCin());
        dto.setFirstName(patient.getFirstName());
        dto.setLastName(patient.getLastName());
        dto.setDateOfBirth(patient.getDateOfBirth());
        dto.setGender(patient.getGender());
        dto.setAddress(patient.getAddress());
        dto.setPhone(patient.getPhone());
        dto.setBloodGroup(patient.getBloodGroup());
        return dto;
    }
}
