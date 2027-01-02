package com.clinicmanager.service;

import com.clinicmanager.dto.AvailabilityDTO;
import com.clinicmanager.exception.DoctorNotFoundException;
import com.clinicmanager.mapper.AvailabilityMapper;
import com.clinicmanager.model.*;
import com.clinicmanager.repository.AvailabilityRepository;
import com.clinicmanager.repository.DoctorAbsenceRepository;
import com.clinicmanager.repository.DoctorRepository;
import com.clinicmanager.util.JPAUtil;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorAbsenceRepository absenceRepository;

    public AvailabilityService() {
        this.availabilityRepository = new AvailabilityRepository();
        this.doctorRepository = new DoctorRepository();
        this.absenceRepository = new DoctorAbsenceRepository();
    }

    public AvailabilityService(AvailabilityRepository availabilityRepository, DoctorRepository doctorRepository, DoctorAbsenceRepository absenceRepository) {
        this.availabilityRepository = availabilityRepository;
        this.doctorRepository = doctorRepository;
        this.absenceRepository = absenceRepository;
    }

    public AvailabilityDTO createAvailability(Long doctorId, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, LocalDate validFrom, LocalDate validTo) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Médecin non trouvé: " + doctorId));

        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new IllegalArgumentException("L'heure de début doit être antérieure à l'heure de fin.");
        }

        try {
            JPAUtil.beginTransaction();
            Availability availability = new Availability(doctor, dayOfWeek, startTime, endTime, AvailabilityStatus.AVAILABLE, validFrom, validTo);
            Availability saved = availabilityRepository.save(availability);
            JPAUtil.commit();
            return AvailabilityMapper.toDTO(saved);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public List<AvailabilityDTO> getDoctorAvailabilities(Long doctorId) {
        return availabilityRepository.findByDoctorId(doctorId).stream()
                .map(AvailabilityMapper::toDTO)
                .collect(Collectors.toList());
    }

    public void deleteAvailability(Long availabilityId) {
        try {
            JPAUtil.beginTransaction();
            availabilityRepository.delete(availabilityId);
            JPAUtil.commit();
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public void addDoctorAbsence(Long doctorId, LocalDate startDate, LocalDate endDate, String reason) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Médecin non trouvé: " + doctorId));
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("La date de fin doit être postérieure à la date de début.");
        }

        try {
            JPAUtil.beginTransaction();
            DoctorAbsence absence = new DoctorAbsence(doctor, startDate, endDate, reason);
            absenceRepository.save(absence);
            JPAUtil.commit();
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public List<DoctorAbsence> getDoctorAbsences(Long doctorId) {
        return absenceRepository.findByDoctorId(doctorId);
    }
}
