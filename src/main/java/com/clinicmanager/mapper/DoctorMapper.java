package com.clinicmanager.mapper;

import com.clinicmanager.dto.DoctorDTO;
import com.clinicmanager.model.Doctor;

public class DoctorMapper {

    public static DoctorDTO toDTO(Doctor doctor) {
        if (doctor == null) return null;
        DoctorDTO dto = new DoctorDTO();
        dto.setId(doctor.getId());
        if (doctor.getUser() != null) {
            dto.setUserId(doctor.getUser().getId());
            dto.setEmail(doctor.getUser().getEmail());
            dto.setActive(doctor.getUser().isActive());
        }
        dto.setMatricule(doctor.getMatricule());
        dto.setFirstName(doctor.getFirstName());
        dto.setLastName(doctor.getLastName());
        dto.setTitle(doctor.getTitle());
        dto.setPhone(doctor.getPhone());
        if (doctor.getSpecialty() != null) {
            dto.setSpecialtyId(doctor.getSpecialty().getId());
            dto.setSpecialtyName(doctor.getSpecialty().getName());
        }
        if (doctor.getDepartment() != null) {
            dto.setDepartmentId(doctor.getDepartment().getId());
            dto.setDepartmentName(doctor.getDepartment().getName());
        }
        return dto;
    }
}
