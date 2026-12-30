package com.clinicmanager.mapper;

import com.clinicmanager.dto.MedicalNoteDTO;
import com.clinicmanager.model.MedicalNote;

public class MedicalNoteMapper {

    public static MedicalNoteDTO toDTO(MedicalNote note) {
        if (note == null) return null;
        MedicalNoteDTO dto = new MedicalNoteDTO();
        dto.setId(note.getId());
        if (note.getDoctor() != null) {
            dto.setDoctorId(note.getDoctor().getId());
            dto.setDoctorName(note.getDoctor().getFullName());
        }
        if (note.getAppointment() != null) {
            dto.setAppointmentId(note.getAppointment().getId());
            if (note.getAppointment().getPatient() != null) {
                dto.setPatientName(note.getAppointment().getPatient().getFullName());
            }
        }
        dto.setDiagnosis(note.getDiagnosis());
        dto.setContent(note.getContent());
        dto.setCreatedAt(note.getCreatedAt());
        dto.setLocked(note.isLocked());
        return dto;
    }
}
