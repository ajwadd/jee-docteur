package com.clinicmanager.service;

import com.clinicmanager.dto.SpecialtyDTO;
import com.clinicmanager.mapper.SpecialtyMapper;
import com.clinicmanager.model.Department;
import com.clinicmanager.model.Specialty;
import com.clinicmanager.repository.DepartmentRepository;
import com.clinicmanager.repository.SpecialtyRepository;
import com.clinicmanager.util.JPAUtil;

import java.util.List;
import java.util.stream.Collectors;

public class SpecialtyService {

    private final SpecialtyRepository specialtyRepository;
    private final DepartmentRepository departmentRepository;

    public SpecialtyService() {
        this.specialtyRepository = new SpecialtyRepository();
        this.departmentRepository = new DepartmentRepository();
    }

    public SpecialtyService(SpecialtyRepository specialtyRepository, DepartmentRepository departmentRepository) {
        this.specialtyRepository = specialtyRepository;
        this.departmentRepository = departmentRepository;
    }

    public List<SpecialtyDTO> getAllSpecialties() {
        return specialtyRepository.findAll().stream()
                .map(SpecialtyMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<SpecialtyDTO> getSpecialtiesByDepartment(Long departmentId) {
        return specialtyRepository.findByDepartmentId(departmentId).stream()
                .map(SpecialtyMapper::toDTO)
                .collect(Collectors.toList());
    }

    public SpecialtyDTO createSpecialty(String name, String description, Long departmentId) {
        try {
            JPAUtil.beginTransaction();

            Department dept = null;
            if (departmentId != null) {
                dept = departmentRepository.findById(departmentId).orElse(null);
            }
            Specialty specialty = new Specialty(name, description, dept);
            Specialty saved = specialtyRepository.save(specialty);

            JPAUtil.commit();
            return SpecialtyMapper.toDTO(saved);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public void deleteSpecialty(Long id) {
        try {
            JPAUtil.beginTransaction();
            specialtyRepository.delete(id);
            JPAUtil.commit();
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }
}
