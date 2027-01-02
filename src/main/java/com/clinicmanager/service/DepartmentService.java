package com.clinicmanager.service;

import com.clinicmanager.dto.DepartmentDTO;
import com.clinicmanager.mapper.DepartmentMapper;
import com.clinicmanager.model.Department;
import com.clinicmanager.repository.DepartmentRepository;
import com.clinicmanager.util.JPAUtil;

import java.util.List;
import java.util.stream.Collectors;

public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService() {
        this.departmentRepository = new DepartmentRepository();
    }

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<DepartmentDTO> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(DepartmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    public DepartmentDTO getDepartmentById(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Département non trouvé: " + id));
        return DepartmentMapper.toDTO(dept);
    }

    public DepartmentDTO createDepartment(String name, String description) {
        try {
            JPAUtil.beginTransaction();
            Department department = new Department(name, description);
            Department saved = departmentRepository.save(department);
            JPAUtil.commit();
            return DepartmentMapper.toDTO(saved);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public void deleteDepartment(Long id) {
        try {
            JPAUtil.beginTransaction();
            departmentRepository.delete(id);
            JPAUtil.commit();
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }
}
