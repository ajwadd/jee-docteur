package com.clinicmanager.mapper;

import com.clinicmanager.dto.AvailabilityDTO;
import com.clinicmanager.model.Availability;

public class AvailabilityMapper {

    public static AvailabilityDTO toDTO(Availability availability) {
        if (availability == null) return null;
        AvailabilityDTO dto = new AvailabilityDTO();
        dto.setId(availability.getId());
        if (availability.getDoctor() != null) {
            dto.setDoctorId(availability.getDoctor().getId());
            dto.setDoctorName(availability.getDoctor().getFullName());
        }
        dto.setDayOfWeek(availability.getDayOfWeek());
        dto.setStartTime(availability.getStartTime());
        dto.setEndTime(availability.getEndTime());
        dto.setStatus(availability.getStatus());
        dto.setValidFrom(availability.getValidFrom());
        dto.setValidTo(availability.getValidTo());
        return dto;
    }
}
