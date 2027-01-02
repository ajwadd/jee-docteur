package com.clinicmanager.controller;

import com.clinicmanager.dto.AppointmentDTO;
import com.clinicmanager.dto.DoctorDTO;
import com.clinicmanager.dto.WaitingListDTO;
import com.clinicmanager.mapper.WaitingListMapper;
import com.clinicmanager.model.AppointmentStatus;
import com.clinicmanager.model.Patient;
import com.clinicmanager.model.WaitingList;
import com.clinicmanager.repository.PatientRepository;
import com.clinicmanager.repository.WaitingListRepository;
import com.clinicmanager.service.AppointmentService;
import com.clinicmanager.service.DoctorService;
import com.clinicmanager.util.TimeParseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {
        "/staff/planning",
        "/staff/appointments",
        "/staff/rescheduling",
        "/staff/waiting-list",
        "/staff/add-waiting-list",
        "/staff/convert-waiting-list"
})
public class StaffServlet extends HttpServlet {

    private final AppointmentService appointmentService = new AppointmentService();
    private final DoctorService doctorService = new DoctorService();
    private final WaitingListRepository waitingListRepository = new WaitingListRepository();
    private final PatientRepository patientRepository = new PatientRepository();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/staff/planning":
            case "/staff/appointments":
                List<AppointmentDTO> allApps = appointmentService.getAllAppointments();
                List<DoctorDTO> doctors = doctorService.getAllDoctors();
                request.setAttribute("appointments", allApps);
                request.setAttribute("doctors", doctors);
                request.getRequestDispatcher(path.equals("/staff/planning") ? "/staff/planning.jsp" : "/staff/appointments.jsp").forward(request, response);
                break;

            case "/staff/rescheduling":
                List<AppointmentDTO> plannedApps = appointmentService.getAllAppointments().stream()
                        .filter(a -> "PLANNED".equals(a.getStatus().name()))
                        .collect(Collectors.toList());
                request.setAttribute("appointments", plannedApps);
                request.getRequestDispatcher("/staff/rescheduling.jsp").forward(request, response);
                break;

            case "/staff/waiting-list":
                List<WaitingListDTO> waitingList = waitingListRepository.findAllUnprocessed().stream()
                        .map(WaitingListMapper::toDTO)
                        .collect(Collectors.toList());
                request.setAttribute("waitingList", waitingList);
                request.setAttribute("patients", patientRepository.findAll());
                request.setAttribute("doctors", doctorService.getAllDoctors());
                request.getRequestDispatcher("/staff/waiting-list.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/staff/rescheduling".equals(path)) {
            try {
                Long appointmentId = Long.parseLong(request.getParameter("appointmentId"));
                LocalDate newDate = LocalDate.parse(request.getParameter("newDate"));
                LocalTime startTime = TimeParseUtil.parse(request.getParameter("startTime"));
                LocalTime endTime = startTime.plusMinutes(30);

                appointmentService.rescheduleAppointment(appointmentId, newDate, startTime, endTime, LocalDateTime.now());
                response.sendRedirect(request.getContextPath() + "/staff/rescheduling?msg=Rendez-vous+replanifie+avec+succes.");
            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() + "/staff/rescheduling?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            }
            return;
        }

        if ("/staff/add-waiting-list".equals(path)) {
            try {
                Long patientId = Long.parseLong(request.getParameter("patientId"));
                Patient patient = patientRepository.findById(patientId).orElseThrow();
                LocalDate requestedDate = LocalDate.parse(request.getParameter("requestedDate"));

                com.clinicmanager.util.JPAUtil.beginTransaction();
                WaitingList item = new WaitingList(patient, null, null, requestedDate);
                waitingListRepository.save(item);
                com.clinicmanager.util.JPAUtil.commit();

                response.sendRedirect(request.getContextPath() + "/staff/waiting-list?msg=Ajoute+a+la+liste+d'attente.");
            } catch (Exception e) {
                com.clinicmanager.util.JPAUtil.rollback();
                response.sendRedirect(request.getContextPath() + "/staff/waiting-list?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            }
            return;
        }

        if ("/staff/convert-waiting-list".equals(path)) {
            try {
                Long waitingListId = Long.parseLong(request.getParameter("waitingListId"));
                Long doctorId = Long.parseLong(request.getParameter("doctorId"));
                LocalDate date = LocalDate.parse(request.getParameter("date"));
                LocalTime startTime = TimeParseUtil.parse(request.getParameter("startTime"));
                LocalTime endTime = startTime.plusMinutes(30);

                WaitingList item = waitingListRepository.findById(waitingListId)
                        .orElseThrow(() -> new IllegalArgumentException("Entrée de liste d'attente non trouvée"));

                // Appointment created by staff (bypassing 2h lead time rule for past/today assignment if needed)
                appointmentService.createAppointment(
                        item.getPatient().getId(),
                        doctorId,
                        null,
                        date,
                        startTime,
                        endTime,
                        com.clinicmanager.model.AppointmentType.CONSULTATION,
                        "Attribuer depuis la liste d'attente",
                        LocalDateTime.now().minusHours(3)
                );

                // Mark item as processed
                com.clinicmanager.util.JPAUtil.beginTransaction();
                item.setProcessed(true);
                waitingListRepository.save(item);
                com.clinicmanager.util.JPAUtil.commit();

                response.sendRedirect(request.getContextPath() + "/staff/waiting-list?msg=" + java.net.URLEncoder.encode("Rendez-vous attribue avec succes au patient!", "UTF-8"));
            } catch (Exception e) {
                com.clinicmanager.util.JPAUtil.rollback();
                response.sendRedirect(request.getContextPath() + "/staff/waiting-list?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            }
            return;
        }
    }
}
