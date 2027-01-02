package com.clinicmanager.service;

import com.clinicmanager.dto.MedicalNoteDTO;
import com.clinicmanager.exception.MedicalNoteLockedException;
import com.clinicmanager.exception.UnauthorizedActionException;
import com.clinicmanager.model.*;
import com.clinicmanager.repository.AppointmentRepository;
import com.clinicmanager.repository.DoctorRepository;
import com.clinicmanager.repository.MedicalNoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicalNoteServiceTest {

    @Mock
    private MedicalNoteRepository medicalNoteRepository;
    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private MedicalNoteService medicalNoteService;

    private Doctor sampleDoctor;
    private Patient samplePatient;
    private Appointment doneAppointment;
    private Appointment plannedAppointment;

    @BeforeEach
    void setUp() {
        User docUser = new User("doc@test.com", "pass", Role.DOCTOR);
        sampleDoctor = new Doctor(docUser, "DOC-001", "Gregory", "House", "Dr.", "0600000000", null, null);
        sampleDoctor.setId(10L);

        User patUser = new User("pat@test.com", "pass", Role.PATIENT);
        samplePatient = new Patient(patUser, "CIN1", "Bob", "Smith", LocalDate.of(1995, 2, 2), Gender.MALE, "Addr", "0611111111", BloodGroup.A_POSITIVE);
        samplePatient.setId(1L);

        doneAppointment = new Appointment(samplePatient, sampleDoctor, null, LocalDate.now().minusDays(1), LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentType.CONSULTATION, AppointmentStatus.DONE, "Consultation");
        doneAppointment.setId(100L);

        plannedAppointment = new Appointment(samplePatient, sampleDoctor, null, LocalDate.now().plusDays(1), LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentType.CONSULTATION, AppointmentStatus.PLANNED, "Future Consultation");
        plannedAppointment.setId(200L);
    }

    @Test
    @DisplayName("Création et verrouillage d'une note médicale sur consultation achevée (DONE)")
    void testCreateMedicalNote_Success() {
        when(doctorRepository.findById(10L)).thenReturn(Optional.of(sampleDoctor));
        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(doneAppointment));
        when(medicalNoteRepository.findByAppointmentId(100L)).thenReturn(Optional.empty());

        MedicalNote created = new MedicalNote(sampleDoctor, doneAppointment, "Diagnostic Test", "Contenu Test");
        created.setId(50L);
        created.setLocked(true);
        when(medicalNoteRepository.save(any(MedicalNote.class))).thenReturn(created);

        MedicalNoteDTO result = medicalNoteService.createMedicalNote(10L, 100L, "Diagnostic Test", "Contenu Test", true);

        assertNotNull(result);
        assertTrue(result.isLocked());
        assertEquals("Diagnostic Test", result.getDiagnosis());
        verify(medicalNoteRepository, times(1)).save(any(MedicalNote.class));
    }

    @Test
    @DisplayName("Refus de création de note médicale si le rendez-vous n'est pas terminé (PLANNED)")
    void testCreateMedicalNote_ForbiddenOnPlannedAppointment() {
        when(doctorRepository.findById(10L)).thenReturn(Optional.of(sampleDoctor));
        when(appointmentRepository.findById(200L)).thenReturn(Optional.of(plannedAppointment));

        assertThrows(UnauthorizedActionException.class, () ->
            medicalNoteService.createMedicalNote(10L, 200L, "Diag", "Content", false)
        );
    }

    @Test
    @DisplayName("Refus de modification si la note est verrouillée (READ ONLY)")
    void testCreateMedicalNote_LockedException() {
        when(doctorRepository.findById(10L)).thenReturn(Optional.of(sampleDoctor));
        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(doneAppointment));

        MedicalNote existingLockedNote = new MedicalNote(sampleDoctor, doneAppointment, "Ancien Diag", "Ancien Contenu");
        existingLockedNote.setLocked(true);
        when(medicalNoteRepository.findByAppointmentId(100L)).thenReturn(Optional.of(existingLockedNote));

        assertThrows(MedicalNoteLockedException.class, () ->
            medicalNoteService.createMedicalNote(10L, 100L, "Nouveau Diag", "Nouveau Contenu", true)
        );
    }
}
