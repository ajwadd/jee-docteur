package com.clinicmanager.controller;

import com.clinicmanager.dto.AppointmentDTO;
import com.clinicmanager.dto.AvailabilityDTO;
import com.clinicmanager.dto.DoctorDTO;
import com.clinicmanager.dto.MedicalNoteDTO;
import com.clinicmanager.model.AppointmentStatus;
import com.clinicmanager.model.User;
import com.clinicmanager.service.AppointmentService;
import com.clinicmanager.service.AvailabilityService;
import com.clinicmanager.service.DoctorService;
import com.clinicmanager.service.MedicalNoteService;
import com.clinicmanager.util.TimeParseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@WebServlet(urlPatterns = {
        "/doctor/dashboard",
        "/doctor/agenda",
        "/doctor/availabilities",
        "/doctor/medical-notes",
        "/doctor/save-note",
        "/doctor/complete-appointment",
        "/doctor/add-absence"
})
public class DoctorServlet extends HttpServlet {

    private final DoctorService doctorService = new DoctorService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final AvailabilityService availabilityService = new AvailabilityService();
    private final MedicalNoteService medicalNoteService = new MedicalNoteService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        DoctorDTO doctor = doctorService.getDoctorByUserId(user.getId());
        request.setAttribute("doctor", doctor);

        String path = request.getServletPath();

        switch (path) {
            case "/doctor/dashboard":
            case "/doctor/agenda":
                List<AppointmentDTO> doctorApps = appointmentService.getDoctorAppointments(doctor.getId());
                long plannedCount = doctorApps.stream().filter(a -> "PLANNED".equals(a.getStatus().name())).count();
                long doneCount = doctorApps.stream().filter(a -> "DONE".equals(a.getStatus().name())).count();
                request.setAttribute("appointments", doctorApps);
                request.setAttribute("plannedCount", plannedCount);
                request.setAttribute("doneCount", doneCount);
                request.getRequestDispatcher(path.equals("/doctor/dashboard") ? "/doctor/dashboard.jsp" : "/doctor/agenda.jsp").forward(request, response);
                break;

            case "/doctor/availabilities":
                List<AvailabilityDTO> availabilities = availabilityService.getDoctorAvailabilities(doctor.getId());
                request.setAttribute("availabilities", availabilities);
                request.setAttribute("absences", availabilityService.getDoctorAbsences(doctor.getId()));
                request.getRequestDispatcher("/doctor/availabilities.jsp").forward(request, response);
                break;

            case "/doctor/medical-notes":
                List<MedicalNoteDTO> notes = medicalNoteService.getDoctorMedicalNotes(doctor.getId());
                request.setAttribute("notes", notes);
                request.getRequestDispatcher("/doctor/medical-notes.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        DoctorDTO doctor = doctorService.getDoctorByUserId(user.getId());

        String path = request.getServletPath();

        if ("/doctor/complete-appointment".equals(path)) {
            try {
                Long appointmentId = Long.parseLong(request.getParameter("appointmentId"));
                appointmentService.updateStatus(appointmentId, AppointmentStatus.DONE);
                response.sendRedirect(request.getContextPath() + "/doctor/agenda?msg=Rendez-vous+marque+comme+TERMINE.");
            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() + "/doctor/agenda?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            }
            return;
        }

        if ("/doctor/save-note".equals(path)) {
            try {
                Long appointmentId = Long.parseLong(request.getParameter("appointmentId"));
                String diagnosis = request.getParameter("diagnosis");
                String content = request.getParameter("content");
                boolean validateAndLock = "true".equalsIgnoreCase(request.getParameter("validateAndLock"));

                medicalNoteService.createMedicalNote(doctor.getId(), appointmentId, diagnosis, content, validateAndLock);
                response.sendRedirect(request.getContextPath() + "/doctor/medical-notes?msg=Note+medicale+enregistree.");
            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() + "/doctor/medical-notes?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            }
            return;
        }

        if ("/doctor/availabilities".equals(path)) {
            try {
                DayOfWeek dayOfWeek = DayOfWeek.valueOf(request.getParameter("dayOfWeek"));
                LocalTime startTime = TimeParseUtil.parse(request.getParameter("startTime"));
                LocalTime endTime = TimeParseUtil.parse(request.getParameter("endTime"));

                availabilityService.createAvailability(doctor.getId(), dayOfWeek, startTime, endTime, LocalDate.now(), LocalDate.now().plusYears(1));
                response.sendRedirect(request.getContextPath() + "/doctor/availabilities?msg=Horaire+ajoute.");
            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() + "/doctor/availabilities?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            }
            return;
        }

        if ("/doctor/add-absence".equals(path)) {
            try {
                LocalDate startDate = LocalDate.parse(request.getParameter("startDate"));
                LocalDate endDate = LocalDate.parse(request.getParameter("endDate"));
                String reason = request.getParameter("reason");

                availabilityService.addDoctorAbsence(doctor.getId(), startDate, endDate, reason);
                response.sendRedirect(request.getContextPath() + "/doctor/availabilities?msg=Absence+enregistree.");
            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() + "/doctor/availabilities?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            }
        }
    }
}
