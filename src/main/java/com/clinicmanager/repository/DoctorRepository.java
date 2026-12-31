package com.clinicmanager.repository;

import com.clinicmanager.model.Doctor;

import java.util.List;
import java.util.Optional;

public class DoctorRepository extends GenericRepository<Doctor> {

    public Optional<Doctor> findByUserId(Long userId) {
        return findSingleResult(
            "SELECT d FROM Doctor d WHERE d.user.id = :userId",
            "userId", userId
        );
    }

    public Optional<Doctor> findByMatricule(String matricule) {
        return findSingleResult(
            "SELECT d FROM Doctor d WHERE LOWER(d.matricule) = LOWER(:matricule)",
            "matricule", matricule.trim()
        );
    }

    @Override
    public List<Doctor> findAll() {
        return findByQuery("SELECT d FROM Doctor d ORDER BY d.lastName ASC, d.firstName ASC");
    }

    public List<Doctor> findBySpecialtyId(Long specialtyId) {
        return findByQuery(
            "SELECT d FROM Doctor d WHERE d.specialty.id = :specialtyId ORDER BY d.lastName ASC",
            "specialtyId", specialtyId
        );
    }

    public List<Doctor> findByDepartmentId(Long departmentId) {
        return findByQuery(
            "SELECT d FROM Doctor d WHERE d.department.id = :departmentId ORDER BY d.lastName ASC",
            "departmentId", departmentId
        );
    }
}
