package com.clinicmanager.service;

import com.clinicmanager.dto.AppointmentDTO;
import com.clinicmanager.exception.*;
import com.clinicmanager.mapper.AppointmentMapper;
import com.clinicmanager.model.*;
import com.clinicmanager.repository.*;
import com.clinicmanager.util.JPAUtil;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final SpecialtyRepository specialtyRepository;
    private final AvailabilityRepository availabilityRepository;
    private final DoctorAbsenceRepository absenceRepository;
    private final MedicalNoteRepository medicalNoteRepository;

    public AppointmentService() {
        this.appointmentRepository = new AppointmentRepository();
        this.patientRepository = new PatientRepository();
        this.doctorRepository = new DoctorRepository();
        this.specialtyRepository = new SpecialtyRepository();
        this.availabilityRepository = new AvailabilityRepository();
        this.absenceRepository = new DoctorAbsenceRepository();
        this.medicalNoteRepository = new MedicalNoteRepository();
    }

    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              DoctorRepository doctorRepository,
                              SpecialtyRepository specialtyRepository,
                              AvailabilityRepository availabilityRepository,
                              DoctorAbsenceRepository absenceRepository,
                              MedicalNoteRepository medicalNoteRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.specialtyRepository = specialtyRepository;
        this.availabilityRepository = availabilityRepository;
        this.absenceRepository = absenceRepository;
        this.medicalNoteRepository = medicalNoteRepository;
    }

    public AppointmentDTO createAppointment(Long patientId, Long doctorId, Long specialtyId,
                                            LocalDate date, LocalTime startTime, LocalTime endTime,
                                            AppointmentType type, String reason, LocalDateTime now) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient non trouvé: " + patientId));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Médecin non trouvé: " + doctorId));

        Specialty specialty = specialtyId != null ? specialtyRepository.findById(specialtyId).orElse(null) : doctor.getSpecialty();

        // 1. Sunday check
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new UnavailableSlotException("La clinique est fermée le dimanche.");
        }

        // 2. Lead time check (>= 2h)
        LocalDateTime appointmentStartDateTime = LocalDateTime.of(date, startTime);
        if (appointmentStartDateTime.isBefore(now.plusHours(2))) {
            throw new UnavailableSlotException("Le rendez-vous doit être pris au moins 2 heures à l'avance.");
        }

        // 3. Doctor leave check
        if (absenceRepository.isDoctorOnLeave(doctorId, date)) {
            throw new UnavailableSlotException("Le médecin est en congé ou absent à cette date.");
        }

        // 3.5 Lunch pause check
        if (startTime.isBefore(TimeSlotService.PAUSE_END) && endTime.isAfter(TimeSlotService.PAUSE_START)) {
            throw new UnavailableSlotException("Le créneau sélectionné chevauche la pause déjeuner (12h00 - 13h00).");
        }

        // 4. Doctor availability check
        List<Availability> availabilities = availabilityRepository.findByDoctorIdAndDay(doctorId, date.getDayOfWeek());
        boolean fitsAvailability = false;
        for (Availability av : availabilities) {
            if ((av.getValidFrom() == null || !date.isBefore(av.getValidFrom())) &&
                (av.getValidTo() == null || !date.isAfter(av.getValidTo())) &&
                !startTime.isBefore(av.getStartTime()) && !endTime.isAfter(av.getEndTime())) {
                fitsAvailability = true;
                break;
            }
        }
        if (!fitsAvailability) {
            throw new UnavailableSlotException("Le créneau sélectionné est en dehors des heures de disponibilité du médecin.");
        }

        // 5. Overlap check
        List<Appointment> overlaps = appointmentRepository.findOverlappingAppointments(doctorId, date, startTime, endTime, null);
        if (!overlaps.isEmpty()) {
            throw new AppointmentConflictException("Ce créneau chevauche un autre rendez-vous existant.");
        }

        try {
            JPAUtil.beginTransaction();
            Appointment appointment = new Appointment(patient, doctor, specialty, date, startTime, endTime, type, AppointmentStatus.PLANNED, reason);
            Appointment saved = appointmentRepository.save(appointment);
            JPAUtil.commit();
            return mapWithNoteFlag(saved);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public void cancelAppointmentByPatient(Long appointmentId, Long patientId, LocalDateTime now) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Rendez-vous non trouvé: " + appointmentId));

        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new UnauthorizedActionException("Vous n'êtes pas autorisé à annuler ce rendez-vous.");
        }

        LocalDateTime appointmentDateTime = LocalDateTime.of(appointment.getAppointmentDate(), appointment.getStartTime());

        // 12 hours notice rule for patient cancellation
        if (appointmentDateTime.isBefore(now.plusHours(12))) {
            throw new UnauthorizedActionException("Un rendez-vous ne peut être annulé par le patient que 12 heures avant l'heure prévue.");
        }

        try {
            JPAUtil.beginTransaction();
            appointment.setStatus(AppointmentStatus.CANCELED);
            appointmentRepository.save(appointment);
            JPAUtil.commit();
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public void cancelAppointmentByStaffOrAdmin(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Rendez-vous non trouvé: " + appointmentId));

        try {
            JPAUtil.beginTransaction();
            appointment.setStatus(AppointmentStatus.CANCELED);
            appointmentRepository.save(appointment);
            JPAUtil.commit();
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public AppointmentDTO updateStatus(Long appointmentId, AppointmentStatus newStatus) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Rendez-vous non trouvé: " + appointmentId));

        try {
            JPAUtil.beginTransaction();
            appointment.setStatus(newStatus);
            Appointment updated = appointmentRepository.save(appointment);
            JPAUtil.commit();
            return mapWithNoteFlag(updated);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public AppointmentDTO rescheduleAppointment(Long appointmentId, LocalDate newDate, LocalTime newStartTime, LocalTime newEndTime, LocalDateTime now) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Rendez-vous non trouvé: " + appointmentId));

        Long doctorId = appointment.getDoctor().getId();

        // 1. Sunday check
        if (newDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new UnavailableSlotException("La clinique est fermée le dimanche.");
        }

        // 2. Lead time check (>= 2h)
        LocalDateTime appointmentStartDateTime = LocalDateTime.of(newDate, newStartTime);
        if (appointmentStartDateTime.isBefore(now.plusHours(2))) {
            throw new UnavailableSlotException("Le rendez-vous doit être planifié au moins 2 heures à l'avance.");
        }

        // 3. Doctor leave check
        if (absenceRepository.isDoctorOnLeave(doctorId, newDate)) {
            throw new UnavailableSlotException("Le médecin est en congé ou absent à cette date. Veuillez choisir une autre date.");
        }

        // 3.5 Lunch pause check
        if (newStartTime.isBefore(TimeSlotService.PAUSE_END) && newEndTime.isAfter(TimeSlotService.PAUSE_START)) {
            throw new UnavailableSlotException("Le créneau sélectionné chevauche la pause déjeuner (12h00 - 13h00).");
        }

        // 4. Doctor availability check
        List<Availability> availabilities = availabilityRepository.findByDoctorIdAndDay(doctorId, newDate.getDayOfWeek());
        boolean fitsAvailability = false;
        for (Availability av : availabilities) {
            if ((av.getValidFrom() == null || !newDate.isBefore(av.getValidFrom())) &&
                (av.getValidTo() == null || !newDate.isAfter(av.getValidTo())) &&
                !newStartTime.isBefore(av.getStartTime()) && !newEndTime.isAfter(av.getEndTime())) {
                fitsAvailability = true;
                break;
            }
        }
        if (!fitsAvailability) {
            throw new UnavailableSlotException("Le créneau sélectionné est en dehors des heures de disponibilité du médecin.");
        }

        // 5. Overlap check excluding current appointment
        List<Appointment> overlaps = appointmentRepository.findOverlappingAppointments(doctorId, newDate, newStartTime, newEndTime, appointmentId);
        if (!overlaps.isEmpty()) {
            throw new AppointmentConflictException("Ce créneau chevauche un autre rendez-vous existant.");
        }

        try {
            JPAUtil.beginTransaction();
            appointment.setAppointmentDate(newDate);
            appointment.setStartTime(newStartTime);
            appointment.setEndTime(newEndTime);
            appointment.setStatus(AppointmentStatus.PLANNED);
            Appointment updated = appointmentRepository.save(appointment);
            JPAUtil.commit();
            return mapWithNoteFlag(updated);
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public List<AppointmentDTO> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::mapWithNoteFlag)
                .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(this::mapWithNoteFlag)
                .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(this::mapWithNoteFlag)
                .collect(Collectors.toList());
    }

    public AppointmentDTO getAppointmentById(Long id) {
        Appointment app = appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException("Rendez-vous non trouvé: " + id));
        return mapWithNoteFlag(app);
    }

    private AppointmentDTO mapWithNoteFlag(Appointment appointment) {
        AppointmentDTO dto = AppointmentMapper.toDTO(appointment);
        dto.setHasMedicalNote(medicalNoteRepository.findByAppointmentId(appointment.getId()).isPresent());
        return dto;
    }
}
