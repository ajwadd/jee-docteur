package com.clinicmanager.repository;

import com.clinicmanager.model.Department;

import java.util.List;
import java.util.Optional;

public class DepartmentRepository extends GenericRepository<Department> {

    @Override
    public Optional<Department> findById(Long id) {
        Optional<Department> opt = super.findById(id);
        // Force le chargement de la collection de spécialités
        opt.ifPresent(dept -> dept.getSpecialties().size());
        return opt;
    }

    @Override
    public List<Department> findAll() {
        List<Department> departments = findByQuery("SELECT d FROM Department d ORDER BY d.name ASC");
        // Force le chargement de la collection de spécialités
        for (Department d : departments) {
            d.getSpecialties().size();
        }
        return departments;
    }
}
