package com.clinicmanager.repository;

import com.clinicmanager.model.Specialty;

import java.util.List;

public class SpecialtyRepository extends GenericRepository<Specialty> {

    @Override
    public List<Specialty> findAll() {
        return findByQuery("SELECT s FROM Specialty s ORDER BY s.name ASC");
    }

    public List<Specialty> findByDepartmentId(Long departmentId) {
        return findByQuery(
            "SELECT s FROM Specialty s WHERE s.department.id = :deptId ORDER BY s.name ASC",
            "deptId", departmentId
        );
    }
}
