package com.clinicmanager.service;

import com.clinicmanager.dto.SlotDTO;
import com.clinicmanager.model.Appointment;
import com.clinicmanager.model.Availability;
import com.clinicmanager.repository.AppointmentRepository;
import com.clinicmanager.repository.AvailabilityRepository;
import com.clinicmanager.repository.DoctorAbsenceRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TimeSlotService {

    private final AvailabilityRepository availabilityRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorAbsenceRepository absenceRepository;

    public static final int SLOT_DURATION_MINUTES = 30;
    public static final int BUFFER_MINUTES = 5;
    public static final int LEAD_TIME_HOURS = 2;
    public static final LocalTime PAUSE_START = LocalTime.of(12, 0);
    public static final LocalTime PAUSE_END = LocalTime.of(13, 0);

    public TimeSlotService() {
        this.availabilityRepository = new AvailabilityRepository();
        this.appointmentRepository = new AppointmentRepository();
        this.absenceRepository = new DoctorAbsenceRepository();
    }

    public TimeSlotService(AvailabilityRepository availabilityRepository,
                           AppointmentRepository appointmentRepository,
                           DoctorAbsenceRepository absenceRepository) {
        this.availabilityRepository = availabilityRepository;
        this.appointmentRepository = appointmentRepository;
        this.absenceRepository = absenceRepository;
    }

    public List<SlotDTO> generateAvailableSlots(Long doctorId, LocalDate date, LocalDateTime currentDateTime) {
        List<SlotDTO> slots = new ArrayList<>();

        // 1. Check if Sunday (Clinic closed)
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return slots;
        }

        // 2. Check if Doctor is on leave/absence on this date
        if (absenceRepository.isDoctorOnLeave(doctorId, date)) {
            return slots;
        }

        // 3. Retrieve Doctor's availabilities for that day of week
        List<Availability> availabilities = availabilityRepository.findByDoctorIdAndDay(doctorId, date.getDayOfWeek());
        if (availabilities.isEmpty()) {
            return slots;
        }

        // 4. Retrieve existing appointments on that date
        List<Appointment> existingAppointments = appointmentRepository.findByDoctorIdAndDate(doctorId, date);

        LocalDateTime leadTimeCutoff = currentDateTime.plusHours(LEAD_TIME_HOURS);

        for (Availability av : availabilities) {
            if (av.getValidFrom() != null && date.isBefore(av.getValidFrom())) continue;
            if (av.getValidTo() != null && date.isAfter(av.getValidTo())) continue;

            LocalTime currentSlotStart = av.getStartTime();
            LocalTime avEnd = av.getEndTime();

            while (currentSlotStart.plusMinutes(SLOT_DURATION_MINUTES).isBefore(avEnd) ||
                   currentSlotStart.plusMinutes(SLOT_DURATION_MINUTES).equals(avEnd)) {

                LocalTime currentSlotEnd = currentSlotStart.plusMinutes(SLOT_DURATION_MINUTES);

                // Exclude Lunch Pause (12:00 -> 13:00)
                boolean overlapsPause = currentSlotStart.isBefore(PAUSE_END) && currentSlotEnd.isAfter(PAUSE_START);

                // Check Lead time of 2 hours
                LocalDateTime slotStartDateTime = LocalDateTime.of(date, currentSlotStart);
                boolean isBeforeLeadTime = slotStartDateTime.isBefore(leadTimeCutoff);

                // Check Overlap with existing appointments
                boolean overlapsExistingAppointment = false;
                for (Appointment app : existingAppointments) {
                    if (currentSlotStart.isBefore(app.getEndTime()) && currentSlotEnd.isAfter(app.getStartTime())) {
                        overlapsExistingAppointment = true;
                        break;
                    }
                }

                boolean available = !overlapsPause && !isBeforeLeadTime && !overlapsExistingAppointment;
                String reason = null;
                if (overlapsPause) reason = "Pause déjeuner (12h-13h)";
                else if (isBeforeLeadTime) reason = "Délai de réservation insuffisant (< 2h)";
                else if (overlapsExistingAppointment) reason = "Créneau déjà réservé";

                if (available) {
                    slots.add(new SlotDTO(currentSlotStart, currentSlotEnd, true, null));
                }

                // Increment slot time with buffer (30 min slot + 5 min buffer = 35 mins step)
                currentSlotStart = currentSlotEnd.plusMinutes(BUFFER_MINUTES);
            }
        }

        return slots;
    }
}
