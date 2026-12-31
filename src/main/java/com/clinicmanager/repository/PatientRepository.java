package com.clinicmanager.repository;

import com.clinicmanager.model.Patient;

import java.util.List;
import java.util.Optional;

public class PatientRepository extends GenericRepository<Patient> {

    public Optional<Patient> findByUserId(Long userId) {
        return findSingleResult(
            "SELECT p FROM Patient p WHERE p.user.id = :userId",
            "userId", userId
        );
    }

    public Optional<Patient> findByCin(String cin) {
        return findSingleResult(
            "SELECT p FROM Patient p WHERE LOWER(p.cin) = LOWER(:cin)",
            "cin", cin.trim()
        );
    }

    @Override
    public List<Patient> findAll() {
        return findByQuery("SELECT p FROM Patient p ORDER BY p.lastName ASC, p.firstName ASC");
    }
}
