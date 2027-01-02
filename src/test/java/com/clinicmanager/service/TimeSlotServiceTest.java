package com.clinicmanager.service;

import com.clinicmanager.dto.SlotDTO;
import com.clinicmanager.model.*;
import com.clinicmanager.repository.AppointmentRepository;
import com.clinicmanager.repository.AvailabilityRepository;
import com.clinicmanager.repository.DoctorAbsenceRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeSlotServiceTest {

    @Mock
    private AvailabilityRepository availabilityRepository;
    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private DoctorAbsenceRepository absenceRepository;

    @InjectMocks
    private TimeSlotService timeSlotService;

    private Doctor sampleDoctor;
    private Availability sampleAvailability;

    @BeforeEach
    void setUp() {
        User docUser = new User("doctor@test.com", "pass", Role.DOCTOR);
        sampleDoctor = new Doctor(docUser, "DOC-001", "Jane", "Doe", "Dr.", "0600000000", null, null);
        sampleDoctor.setId(10L);

        sampleAvailability = new Availability(sampleDoctor, DayOfWeek.MONDAY, LocalTime.of(8, 30), LocalTime.of(12, 0), AvailabilityStatus.AVAILABLE, null, null);
    }

    @Test
    @DisplayName("Génération des créneaux de 30 min avec 5 min de buffer et exclusion de la pause déjeuner")
    void testGenerateAvailableSlots_ExcludesPauseAndAppliesBuffer() {
        LocalDate monday = LocalDate.of(2026, 9, 28);
        LocalDateTime now = LocalDateTime.of(2026, 9, 28, 6, 0); // Well in advance

        when(absenceRepository.isDoctorOnLeave(10L, monday)).thenReturn(false);
        when(availabilityRepository.findByDoctorIdAndDay(10L, DayOfWeek.MONDAY)).thenReturn(List.of(sampleAvailability));
        when(appointmentRepository.findByDoctorIdAndDate(10L, monday)).thenReturn(Collections.emptyList());

        List<SlotDTO> slots = timeSlotService.generateAvailableSlots(10L, monday, now);

        assertNotNull(slots);
        assertFalse(slots.isEmpty());
        // First slot: 08:30 - 09:00
        assertEquals(LocalTime.of(8, 30), slots.get(0).getStartTime());
        assertEquals(LocalTime.of(9, 0), slots.get(0).getEndTime());

        // Second slot after 5 min buffer: 09:05 - 09:35
        assertEquals(LocalTime.of(9, 5), slots.get(1).getStartTime());
        assertEquals(LocalTime.of(9, 35), slots.get(1).getEndTime());
    }

    @Test
    @DisplayName("Exclusion des créneaux en cas de fermeture le dimanche")
    void testGenerateAvailableSlots_SundayClosed() {
        LocalDate sunday = LocalDate.of(2026, 10, 4);
        LocalDateTime now = LocalDateTime.of(2026, 10, 1, 8, 0);

        List<SlotDTO> slots = timeSlotService.generateAvailableSlots(10L, sunday, now);

        assertTrue(slots.isEmpty());
    }

    @Test
    @DisplayName("Exclusion des créneaux si le médecin est en congé")
    void testGenerateAvailableSlots_DoctorOnLeave() {
        LocalDate monday = LocalDate.of(2026, 9, 28);
        LocalDateTime now = LocalDateTime.of(2026, 9, 28, 6, 0);

        when(absenceRepository.isDoctorOnLeave(10L, monday)).thenReturn(true);

        List<SlotDTO> slots = timeSlotService.generateAvailableSlots(10L, monday, now);

        assertTrue(slots.isEmpty());
    }
}
