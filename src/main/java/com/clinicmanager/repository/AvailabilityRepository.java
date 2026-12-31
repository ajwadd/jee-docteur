package com.clinicmanager.repository;

import com.clinicmanager.model.Availability;

import java.time.DayOfWeek;
import java.util.List;

public class AvailabilityRepository extends GenericRepository<Availability> {

    public List<Availability> findByDoctorId(Long doctorId) {
        return findByQuery(
            "SELECT a FROM Availability a WHERE a.doctor.id = :doctorId ORDER BY a.dayOfWeek ASC, a.startTime ASC",
            "doctorId", doctorId
        );
    }

    public List<Availability> findByDoctorIdAndDay(Long doctorId, DayOfWeek dayOfWeek) {
        return findByQuery(
            "SELECT a FROM Availability a WHERE a.doctor.id = :doctorId AND a.dayOfWeek = :dayOfWeek",
            "doctorId", doctorId,
            "dayOfWeek", dayOfWeek
        );
    }
}
