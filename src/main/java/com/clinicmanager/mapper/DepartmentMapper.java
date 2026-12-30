package com.clinicmanager.mapper;

import com.clinicmanager.dto.DepartmentDTO;
import com.clinicmanager.model.Department;

public class DepartmentMapper {

    public static DepartmentDTO toDTO(Department department) {
        if (department == null) return null;
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(department.getId());
        dto.setName(department.getName());
        dto.setDescription(department.getDescription());
        dto.setSpecialtyCount(department.getSpecialties() != null ? department.getSpecialties().size() : 0);
        return dto;
    }
}
