package com.clinicmanager.service;

import com.clinicmanager.dto.PatientDTO;
import com.clinicmanager.exception.UserNotFoundException;
import com.clinicmanager.mapper.PatientMapper;
import com.clinicmanager.model.BloodGroup;
import com.clinicmanager.model.Gender;
import com.clinicmanager.model.Patient;
import com.clinicmanager.repository.PatientRepository;
import com.clinicmanager.util.JPAUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService() {
        this.patientRepository = new PatientRepository();
    }

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public PatientDTO getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Patient non trouvé avec l'id: " + id));
        return PatientMapper.toDTO(patient);
    }

    public PatientDTO getPatientByUserId(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("Patient non trouvé pour l'utilisateur id: " + userId));
        return PatientMapper.toDTO(patient);
    }

    public List<PatientDTO> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(PatientMapper::toDTO)
                .collect(Collectors.toList());
    }

    public PatientDTO updatePatientProfile(Long patientId, String cin, String firstName, String lastName,
                                           LocalDate dateOfBirth, Gender gender, String address,
                                           String phone, BloodGroup bloodGroup) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient non trouvé avec l'id: " + patientId));

        try {
            JPAUtil.beginTransaction();

            patient.setCin(cin);
            patient.setFirstName(firstName);
            patient.setLastName(lastName);
            patient.setDateOfBirth(dateOfBirth);
            patient.setGender(gender);
            patient.setAddress(address);
            patient.setPhone(phone);
            patient.setBloodGroup(bloodGroup);

            Patient updated = patientRepository.save(patient);

            JPAUtil.commit();
            return PatientMapper.toDTO(updated);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }
}
