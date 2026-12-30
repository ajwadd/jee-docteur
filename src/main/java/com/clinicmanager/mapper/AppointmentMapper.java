package com.clinicmanager.mapper;

import com.clinicmanager.dto.AppointmentDTO;
import com.clinicmanager.model.Appointment;

public class AppointmentMapper {

    public static AppointmentDTO toDTO(Appointment appointment) {
        if (appointment == null) return null;
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(appointment.getId());
        if (appointment.getPatient() != null) {
            dto.setPatientId(appointment.getPatient().getId());
            dto.setPatientName(appointment.getPatient().getFullName());
            dto.setPatientPhone(appointment.getPatient().getPhone());
        }
        if (appointment.getDoctor() != null) {
            dto.setDoctorId(appointment.getDoctor().getId());
            dto.setDoctorName(appointment.getDoctor().getFullName());
        }
        if (appointment.getSpecialty() != null) {
            dto.setSpecialtyId(appointment.getSpecialty().getId());
            dto.setSpecialtyName(appointment.getSpecialty().getName());
        }
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setStartTime(appointment.getStartTime());
        dto.setEndTime(appointment.getEndTime());
        dto.setType(appointment.getType());
        dto.setStatus(appointment.getStatus());
        dto.setReason(appointment.getReason());
        return dto;
    }
}
