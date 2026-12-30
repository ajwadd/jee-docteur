package com.clinicmanager.mapper;

import com.clinicmanager.dto.SpecialtyDTO;
import com.clinicmanager.model.Specialty;

public class SpecialtyMapper {

    public static SpecialtyDTO toDTO(Specialty specialty) {
        if (specialty == null) return null;
        SpecialtyDTO dto = new SpecialtyDTO();
        dto.setId(specialty.getId());
        dto.setName(specialty.getName());
        dto.setDescription(specialty.getDescription());
        if (specialty.getDepartment() != null) {
            dto.setDepartmentId(specialty.getDepartment().getId());
            dto.setDepartmentName(specialty.getDepartment().getName());
        }
        return dto;
    }
}
