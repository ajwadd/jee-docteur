package com.clinicmanager.repository;

import com.clinicmanager.model.MedicalNote;

import java.util.List;
import java.util.Optional;

public class MedicalNoteRepository extends GenericRepository<MedicalNote> {

    public Optional<MedicalNote> findByAppointmentId(Long appointmentId) {
        return findSingleResult(
            "SELECT n FROM MedicalNote n WHERE n.appointment.id = :appId",
            "appId", appointmentId
        );
    }

    public List<MedicalNote> findByDoctorId(Long doctorId) {
        return findByQuery(
            "SELECT n FROM MedicalNote n WHERE n.doctor.id = :doctorId ORDER BY n.createdAt DESC",
            "doctorId", doctorId
        );
    }

    public List<MedicalNote> findByPatientId(Long patientId) {
        return findByQuery(
            "SELECT n FROM MedicalNote n WHERE n.appointment.patient.id = :patientId ORDER BY n.createdAt DESC",
            "patientId", patientId
        );
    }
}
