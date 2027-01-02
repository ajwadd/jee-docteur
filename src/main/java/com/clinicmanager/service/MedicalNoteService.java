package com.clinicmanager.service;

import com.clinicmanager.dto.MedicalNoteDTO;
import com.clinicmanager.exception.AppointmentNotFoundException;
import com.clinicmanager.exception.DoctorNotFoundException;
import com.clinicmanager.exception.MedicalNoteLockedException;
import com.clinicmanager.exception.UnauthorizedActionException;
import com.clinicmanager.mapper.MedicalNoteMapper;
import com.clinicmanager.model.Appointment;
import com.clinicmanager.model.AppointmentStatus;
import com.clinicmanager.model.Doctor;
import com.clinicmanager.model.MedicalNote;
import com.clinicmanager.repository.AppointmentRepository;
import com.clinicmanager.repository.DoctorRepository;
import com.clinicmanager.repository.MedicalNoteRepository;
import com.clinicmanager.util.JPAUtil;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MedicalNoteService {

    private final MedicalNoteRepository medicalNoteRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public MedicalNoteService() {
        this.medicalNoteRepository = new MedicalNoteRepository();
        this.appointmentRepository = new AppointmentRepository();
        this.doctorRepository = new DoctorRepository();
    }

    public MedicalNoteService(MedicalNoteRepository medicalNoteRepository,
                              AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository) {
        this.medicalNoteRepository = medicalNoteRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    public MedicalNoteDTO createMedicalNote(Long doctorId, Long appointmentId, String diagnosis, String content, boolean validateAndLock) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Médecin non trouvé: " + doctorId));

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Rendez-vous non trouvé: " + appointmentId));

        // Rule: Note only for DONE appointments
        if (appointment.getStatus() != AppointmentStatus.DONE) {
            throw new UnauthorizedActionException("Une note médicale ne peut être créée que pour un rendez-vous achevé (statut DONE).");
        }

        // Rule: Doctor must match appointment doctor
        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new UnauthorizedActionException("Le médecin connecté n'est pas le médecin traitant de ce rendez-vous.");
        }

        Optional<MedicalNote> existingOpt = medicalNoteRepository.findByAppointmentId(appointmentId);
        MedicalNote note;
        if (existingOpt.isPresent()) {
            note = existingOpt.get();
            if (note.isLocked()) {
                throw new MedicalNoteLockedException("Cette note médicale est verrouillée en LECTURE SEULE et ne peut plus être modifiée.");
            }
            note.setDiagnosis(diagnosis);
            note.setContent(content);
        } else {
            note = new MedicalNote(doctor, appointment, diagnosis, content);
        }

        if (validateAndLock) {
            note.setLocked(true);
        }

        try {
            JPAUtil.beginTransaction();
            MedicalNote saved = medicalNoteRepository.save(note);
            JPAUtil.commit();
            return MedicalNoteMapper.toDTO(saved);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public MedicalNoteDTO getNoteByAppointmentId(Long appointmentId) {
        MedicalNote note = medicalNoteRepository.findByAppointmentId(appointmentId)
                .orElse(null);
        return MedicalNoteMapper.toDTO(note);
    }

    public List<MedicalNoteDTO> getDoctorMedicalNotes(Long doctorId) {
        return medicalNoteRepository.findByDoctorId(doctorId).stream()
                .map(MedicalNoteMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<MedicalNoteDTO> getPatientMedicalNotes(Long patientId) {
        return medicalNoteRepository.findByPatientId(patientId).stream()
                .map(MedicalNoteMapper::toDTO)
                .collect(Collectors.toList());
    }
}
