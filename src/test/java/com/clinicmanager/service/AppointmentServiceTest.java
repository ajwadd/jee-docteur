package com.clinicmanager.service;

import com.clinicmanager.dto.AppointmentDTO;
import com.clinicmanager.exception.*;
import com.clinicmanager.model.*;
import com.clinicmanager.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private SpecialtyRepository specialtyRepository;
    @Mock
    private AvailabilityRepository availabilityRepository;
    @Mock
    private DoctorAbsenceRepository absenceRepository;
    @Mock
    private MedicalNoteRepository medicalNoteRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private Patient samplePatient;
    private Doctor sampleDoctor;
    private Specialty sampleSpecialty;
    private Availability sampleAvailability;

    @BeforeEach
    void setUp() {
        User patUser = new User("patient@test.com", "pass", Role.PATIENT);
        samplePatient = new Patient(patUser, "CIN123", "Alice", "Smith", LocalDate.of(1990, 1, 1), Gender.FEMALE, "Address", "0600000000", BloodGroup.O_POSITIVE);
        samplePatient.setId(1L);

        User docUser = new User("doc@test.com", "pass", Role.DOCTOR);
        sampleDoctor = new Doctor(docUser, "DOC-100", "John", "Doe", "Dr.", "0611111111", null, null);
        sampleDoctor.setId(10L);

        sampleSpecialty = new Specialty("Cardiologie", "Desc", null);
        sampleSpecialty.setId(100L);
        sampleDoctor.setSpecialty(sampleSpecialty);

        sampleAvailability = new Availability(sampleDoctor, DayOfWeek.MONDAY, LocalTime.of(8, 30), LocalTime.of(17, 30), AvailabilityStatus.AVAILABLE, null, null);
    }

    @Test
    @DisplayName("Création d'un rendez-vous valide")
    void testCreateAppointment_Success() {
        LocalDate monday = LocalDate.of(2026, 9, 28); // A Monday
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(10, 30);
        LocalDateTime now = LocalDateTime.of(2026, 9, 28, 7, 0); // 3h lead time

        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(doctorRepository.findById(10L)).thenReturn(Optional.of(sampleDoctor));
        when(specialtyRepository.findById(100L)).thenReturn(Optional.of(sampleSpecialty));
        when(absenceRepository.isDoctorOnLeave(10L, monday)).thenReturn(false);
        when(availabilityRepository.findByDoctorIdAndDay(10L, DayOfWeek.MONDAY)).thenReturn(List.of(sampleAvailability));
        when(appointmentRepository.findOverlappingAppointments(eq(10L), eq(monday), eq(startTime), eq(endTime), any())).thenReturn(Collections.emptyList());

        Appointment savedApp = new Appointment(samplePatient, sampleDoctor, sampleSpecialty, monday, startTime, endTime, AppointmentType.CONSULTATION, AppointmentStatus.PLANNED, "Checkup");
        savedApp.setId(500L);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedApp);
        when(medicalNoteRepository.findByAppointmentId(500L)).thenReturn(Optional.empty());

        AppointmentDTO result = appointmentService.createAppointment(1L, 10L, 100L, monday, startTime, endTime, AppointmentType.CONSULTATION, "Checkup", now);

        assertNotNull(result);
        assertEquals(500L, result.getId());
        assertEquals("PLANNED", result.getStatus().name());
        verify(appointmentRepository, times(1)).save(any(Appointment.class));
    }

    @Test
    @DisplayName("Échec si délai de réservation < 2h (Lead time rule)")
    void testCreateAppointment_InsufficientLeadTime() {
        LocalDate today = LocalDate.of(2026, 9, 28);
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(10, 30);
        LocalDateTime now = LocalDateTime.of(2026, 9, 28, 9, 0); // Only 1h lead time

        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(doctorRepository.findById(10L)).thenReturn(Optional.of(sampleDoctor));

        assertThrows(UnavailableSlotException.class, () ->
            appointmentService.createAppointment(1L, 10L, 100L, today, startTime, endTime, AppointmentType.CONSULTATION, "Checkup", now)
        );
    }

    @Test
    @DisplayName("Échec si la clinique est fermée le dimanche")
    void testCreateAppointment_SundayClosed() {
        LocalDate sunday = LocalDate.of(2026, 10, 4); // Sunday
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(10, 30);
        LocalDateTime now = LocalDateTime.of(2026, 10, 1, 8, 0);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(doctorRepository.findById(10L)).thenReturn(Optional.of(sampleDoctor));

        assertThrows(UnavailableSlotException.class, () ->
            appointmentService.createAppointment(1L, 10L, 100L, sunday, startTime, endTime, AppointmentType.CONSULTATION, "Checkup", now)
        );
    }

    @Test
    @DisplayName("Échec si le créneau chevauche un autre rendez-vous (AppointmentConflictException)")
    void testCreateAppointment_ConflictOverlap() {
        LocalDate monday = LocalDate.of(2026, 9, 28);
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(10, 30);
        LocalDateTime now = LocalDateTime.of(2026, 9, 28, 7, 0);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(doctorRepository.findById(10L)).thenReturn(Optional.of(sampleDoctor));
        when(specialtyRepository.findById(100L)).thenReturn(Optional.of(sampleSpecialty));
        when(absenceRepository.isDoctorOnLeave(10L, monday)).thenReturn(false);
        when(availabilityRepository.findByDoctorIdAndDay(10L, DayOfWeek.MONDAY)).thenReturn(List.of(sampleAvailability));
        when(appointmentRepository.findOverlappingAppointments(eq(10L), eq(monday), eq(startTime), eq(endTime), any()))
                .thenReturn(List.of(new Appointment()));

        assertThrows(AppointmentConflictException.class, () ->
            appointmentService.createAppointment(1L, 10L, 100L, monday, startTime, endTime, AppointmentType.CONSULTATION, "Checkup", now)
        );
    }

    @Test
    @DisplayName("Refus d'annulation par le patient à moins de 12h d'avance (Règle des 12h)")
    void testCancelAppointmentByPatient_ForbiddenNoticeLessThan12h() {
        LocalDate appDate = LocalDate.of(2026, 9, 28);
        LocalTime appTime = LocalTime.of(14, 0);
        Appointment app = new Appointment(samplePatient, sampleDoctor, sampleSpecialty, appDate, appTime, appTime.plusMinutes(30), AppointmentType.CONSULTATION, AppointmentStatus.PLANNED, "Reason");
        app.setId(1000L);

        when(appointmentRepository.findById(1000L)).thenReturn(Optional.of(app));

        // Now is 2026-09-28 08:00 (only 6 hours before appointment at 14:00)
        LocalDateTime now = LocalDateTime.of(2026, 9, 28, 8, 0);

        assertThrows(UnauthorizedActionException.class, () ->
            appointmentService.cancelAppointmentByPatient(1000L, 1L, now)
        );
    }
}
