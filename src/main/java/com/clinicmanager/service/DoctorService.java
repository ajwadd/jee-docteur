package com.clinicmanager.service;

import com.clinicmanager.dto.DoctorDTO;
import com.clinicmanager.exception.DoctorNotFoundException;
import com.clinicmanager.exception.DuplicateEmailException;
import com.clinicmanager.exception.DuplicateMatriculeException;
import com.clinicmanager.mapper.DoctorMapper;
import com.clinicmanager.model.*;
import com.clinicmanager.repository.DepartmentRepository;
import com.clinicmanager.repository.DoctorRepository;
import com.clinicmanager.repository.SpecialtyRepository;
import com.clinicmanager.repository.UserRepository;
import com.clinicmanager.util.JPAUtil;
import com.clinicmanager.util.PasswordUtil;

import java.util.List;
import java.util.stream.Collectors;

public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final SpecialtyRepository specialtyRepository;

    public DoctorService() {
        this.doctorRepository = new DoctorRepository();
        this.userRepository = new UserRepository();
        this.departmentRepository = new DepartmentRepository();
        this.specialtyRepository = new SpecialtyRepository();
    }

    public DoctorService(DoctorRepository doctorRepository, UserRepository userRepository,
                         DepartmentRepository departmentRepository, SpecialtyRepository specialtyRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.specialtyRepository = specialtyRepository;
    }

    public DoctorDTO createDoctor(String email, String password, String matricule, String firstName,
                                  String lastName, String title, String phone, Long specialtyId, Long departmentId) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateEmailException("L'email " + email + " est déjà utilisé.");
        }
        if (doctorRepository.findByMatricule(matricule).isPresent()) {
            throw new DuplicateMatriculeException("Le matricule " + matricule + " existe déjà.");
        }

        try {
            JPAUtil.beginTransaction();

            User user = new User(email, PasswordUtil.hashPassword(password), Role.DOCTOR);
            User savedUser = userRepository.save(user);

            Specialty specialty = specialtyId != null ? specialtyRepository.findById(specialtyId).orElse(null) : null;
            Department department = departmentId != null ? departmentRepository.findById(departmentId).orElse(null) : null;

            Doctor doctor = new Doctor(savedUser, matricule, firstName, lastName, title, phone, specialty, department);
            Doctor savedDoctor = doctorRepository.save(doctor);

            JPAUtil.commit();
            return DoctorMapper.toDTO(savedDoctor);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public DoctorDTO getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException("Médecin non trouvé avec l'id: " + id));
        return DoctorMapper.toDTO(doctor);
    }

    public DoctorDTO getDoctorByUserId(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new DoctorNotFoundException("Médecin non trouvé pour l'utilisateur id: " + userId));
        return DoctorMapper.toDTO(doctor);
    }

    public List<DoctorDTO> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(DoctorMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<DoctorDTO> getDoctorsBySpecialty(Long specialtyId) {
        return doctorRepository.findBySpecialtyId(specialtyId).stream()
                .map(DoctorMapper::toDTO)
                .collect(Collectors.toList());
    }

    public DoctorDTO updateDoctor(Long doctorId, String firstName, String lastName, String title, String phone, Long specialtyId, Long departmentId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Médecin non trouvé avec l'id: " + doctorId));

        try {
            JPAUtil.beginTransaction();

            doctor.setFirstName(firstName);
            doctor.setLastName(lastName);
            doctor.setTitle(title);
            doctor.setPhone(phone);

            if (specialtyId != null) {
                doctor.setSpecialty(specialtyRepository.findById(specialtyId).orElse(null));
            }
            if (departmentId != null) {
                doctor.setDepartment(departmentRepository.findById(departmentId).orElse(null));
            }

            Doctor updated = doctorRepository.save(doctor);

            JPAUtil.commit();
            return DoctorMapper.toDTO(updated);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }
}
