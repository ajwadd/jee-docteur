package com.clinicmanager.mapper;

import com.clinicmanager.dto.WaitingListDTO;
import com.clinicmanager.model.WaitingList;

public class WaitingListMapper {

    public static WaitingListDTO toDTO(WaitingList item) {
        if (item == null) return null;
        WaitingListDTO dto = new WaitingListDTO();
        dto.setId(item.getId());
        if (item.getPatient() != null) {
            dto.setPatientId(item.getPatient().getId());
            dto.setPatientName(item.getPatient().getFullName());
            dto.setPatientPhone(item.getPatient().getPhone());
        }
        if (item.getDoctor() != null) {
            dto.setDoctorId(item.getDoctor().getId());
            dto.setDoctorName(item.getDoctor().getFullName());
        }
        if (item.getSpecialty() != null) {
            dto.setSpecialtyId(item.getSpecialty().getId());
            dto.setSpecialtyName(item.getSpecialty().getName());
        }
        dto.setRequestedDate(item.getRequestedDate());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setProcessed(item.isProcessed());
        return dto;
    }
}
