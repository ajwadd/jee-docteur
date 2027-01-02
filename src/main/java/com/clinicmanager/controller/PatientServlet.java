package com.clinicmanager.controller;

import com.clinicmanager.dto.AppointmentDTO;
import com.clinicmanager.dto.DoctorDTO;
import com.clinicmanager.dto.MedicalNoteDTO;
import com.clinicmanager.dto.PatientDTO;
import com.clinicmanager.dto.SpecialtyDTO;
import com.clinicmanager.model.AppointmentType;
import com.clinicmanager.model.User;
import com.clinicmanager.service.AppointmentService;
import com.clinicmanager.service.DoctorService;
import com.clinicmanager.service.MedicalNoteService;
import com.clinicmanager.service.PatientService;
import com.clinicmanager.service.SpecialtyService;
import com.clinicmanager.util.TimeParseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@WebServlet(urlPatterns = {
        "/patient/dashboard",
        "/patient/book-appointment",
        "/patient/my-appointments",
        "/patient/history",
        "/patient/cancel-appointment"
})
public class PatientServlet extends HttpServlet {

    private final PatientService patientService = new PatientService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final DoctorService doctorService = new DoctorService();
    private final SpecialtyService specialtyService = new SpecialtyService();
    private final MedicalNoteService medicalNoteService = new MedicalNoteService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        PatientDTO patient = patientService.getPatientByUserId(user.getId());
        request.setAttribute("patient", patient);

        String path = request.getServletPath();

        switch (path) {
            case "/patient/dashboard":
                List<AppointmentDTO> allApps = appointmentService.getPatientAppointments(patient.getId());
                long plannedCount = allApps.stream().filter(a -> "PLANNED".equals(a.getStatus().name())).count();
                long doneCount = allApps.stream().filter(a -> "DONE".equals(a.getStatus().name())).count();
                request.setAttribute("appointments", allApps);
                request.setAttribute("plannedCount", plannedCount);
                request.setAttribute("doneCount", doneCount);
                request.getRequestDispatcher("/patient/dashboard.jsp").forward(request, response);
                break;

            case "/patient/book-appointment":
                List<SpecialtyDTO> specialties = specialtyService.getAllSpecialties();
                List<DoctorDTO> doctors = doctorService.getAllDoctors();
                request.setAttribute("specialties", specialties);
                request.setAttribute("doctors", doctors);
                request.getRequestDispatcher("/patient/book-appointment.jsp").forward(request, response);
                break;

            case "/patient/my-appointments":
                List<AppointmentDTO> myApps = appointmentService.getPatientAppointments(patient.getId());
                request.setAttribute("appointments", myApps);
                request.getRequestDispatcher("/patient/my-appointments.jsp").forward(request, response);
                break;

            case "/patient/history":
                List<AppointmentDTO> historyApps = appointmentService.getPatientAppointments(patient.getId());
                List<MedicalNoteDTO> medicalNotes = medicalNoteService.getPatientMedicalNotes(patient.getId());
                request.setAttribute("appointments", historyApps);
                request.setAttribute("notes", medicalNotes);
                request.getRequestDispatcher("/patient/history.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        PatientDTO patient = patientService.getPatientByUserId(user.getId());

        String path = request.getServletPath();

        if ("/patient/book-appointment".equals(path)) {
            try {
                Long doctorId = Long.parseLong(request.getParameter("doctorId"));
                Long specialtyId = request.getParameter("specialtyId") != null && !request.getParameter("specialtyId").isEmpty() ?
                        Long.parseLong(request.getParameter("specialtyId")) : null;
                LocalDate date = LocalDate.parse(request.getParameter("date"));

                String slotTimeStr = request.getParameter("slotTime"); // e.g. "09:00" or "09:00-09:30"
                LocalTime startTime;
                LocalTime endTime;
                if (slotTimeStr.contains("-")) {
                    String[] parts = slotTimeStr.split("-");
                    startTime = TimeParseUtil.parse(parts[0]);
                    endTime = TimeParseUtil.parse(parts[1]);
                } else {
                    startTime = TimeParseUtil.parse(slotTimeStr);
                    endTime = startTime.plusMinutes(30);
                }

                AppointmentType type = AppointmentType.valueOf(request.getParameter("type"));
                String reason = request.getParameter("reason");

                appointmentService.createAppointment(patient.getId(), doctorId, specialtyId, date, startTime, endTime, type, reason, LocalDateTime.now());

                response.sendRedirect(request.getContextPath() + "/patient/my-appointments?msg=Rendez-vous+reserve+avec+succes.");
            } catch (Exception e) {
                request.setAttribute("error", e.getMessage());
                doGet(request, response);
            }
            return;
        }

        if ("/patient/cancel-appointment".equals(path)) {
            try {
                Long appointmentId = Long.parseLong(request.getParameter("appointmentId"));
                appointmentService.cancelAppointmentByPatient(appointmentId, patient.getId(), LocalDateTime.now());
                response.sendRedirect(request.getContextPath() + "/patient/my-appointments?msg=Rendez-vous+annule.");
            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() + "/patient/my-appointments?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            }
        }
    }
}
