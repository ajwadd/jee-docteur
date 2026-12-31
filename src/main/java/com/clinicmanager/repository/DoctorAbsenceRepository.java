package com.clinicmanager.repository;

import com.clinicmanager.model.DoctorAbsence;

import java.time.LocalDate;
import java.util.List;

public class DoctorAbsenceRepository extends GenericRepository<DoctorAbsence> {

    public List<DoctorAbsence> findByDoctorId(Long doctorId) {
        return findByQuery(
            "SELECT a FROM DoctorAbsence a WHERE a.doctor.id = :doctorId ORDER BY a.startDate DESC",
            "doctorId", doctorId
        );
    }

    public boolean isDoctorOnLeave(Long doctorId, LocalDate date) {
        long count = countByQuery(
            "SELECT COUNT(a) FROM DoctorAbsence a WHERE a.doctor.id = :doctorId AND a.startDate <= :date AND a.endDate >= :date",
            "doctorId", doctorId,
            "date", date
        );
        return count > 0;
    }
}
