package com.clinicmanager.repository;

import com.clinicmanager.model.Appointment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AppointmentRepository extends GenericRepository<Appointment> {

    @Override
    public List<Appointment> findAll() {
        return findByQuery("SELECT a FROM Appointment a ORDER BY a.appointmentDate DESC, a.startTime DESC");
    }

    public List<Appointment> findByPatientId(Long patientId) {
        return findByQuery(
            "SELECT a FROM Appointment a WHERE a.patient.id = :patientId ORDER BY a.appointmentDate DESC, a.startTime DESC",
            "patientId", patientId
        );
    }

    public List<Appointment> findByDoctorId(Long doctorId) {
        return findByQuery(
            "SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId ORDER BY a.appointmentDate DESC, a.startTime DESC",
            "doctorId", doctorId
        );
    }

    public List<Appointment> findByDoctorIdAndDate(Long doctorId, LocalDate date) {
        return findByQuery(
            "SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.status != com.clinicmanager.model.AppointmentStatus.CANCELED ORDER BY a.startTime ASC",
            "doctorId", doctorId,
            "date", date
        );
    }

    /**
     * Recherche les rendez-vous qui chevauchent un créneau donné pour un médecin.
     * Utilise une requête construite dynamiquement pour exclure optionnellement un RDV.
     */
    public List<Appointment> findOverlappingAppointments(Long doctorId, LocalDate date,
                                                          LocalTime startTime, LocalTime endTime,
                                                          Long excludeId) {
        EntityManager em = getEntityManager();

        String jpql = "SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
                      "AND a.appointmentDate = :date " +
                      "AND a.status != com.clinicmanager.model.AppointmentStatus.CANCELED " +
                      "AND a.startTime < :endTime AND a.endTime > :startTime";

        if (excludeId != null) {
            jpql += " AND a.id != :excludeId";
        }

        TypedQuery<Appointment> query = em.createQuery(jpql, Appointment.class);
        query.setParameter("doctorId", doctorId);
        query.setParameter("date", date);
        query.setParameter("startTime", startTime);
        query.setParameter("endTime", endTime);

        if (excludeId != null) {
            query.setParameter("excludeId", excludeId);
        }

        return query.getResultList();
    }
}
