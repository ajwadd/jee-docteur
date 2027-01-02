package com.clinicmanager.controller;

import com.clinicmanager.dto.DoctorDTO;
import com.clinicmanager.dto.PatientDTO;
import com.clinicmanager.model.BloodGroup;
import com.clinicmanager.model.Gender;
import com.clinicmanager.model.Role;
import com.clinicmanager.model.User;
import com.clinicmanager.service.AuthService;
import com.clinicmanager.service.DoctorService;
import com.clinicmanager.service.PatientService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet(urlPatterns = {"/profile"})
public class ProfileServlet extends HttpServlet {

    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user.getRole() == Role.PATIENT) {
            try {
                PatientDTO patient = patientService.getPatientByUserId(user.getId());
                request.setAttribute("patient", patient);
            } catch (Exception ignored) {}
        } else if (user.getRole() == Role.DOCTOR) {
            try {
                DoctorDTO doctor = doctorService.getDoctorByUserId(user.getId());
                request.setAttribute("doctor", doctor);
            } catch (Exception ignored) {}
        }

        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        String action = request.getParameter("action");

        try {
            if ("changePassword".equals(action)) {
                String oldPass = request.getParameter("oldPassword");
                String newPass = request.getParameter("newPassword");
                authService.changePassword(user.getId(), oldPass, newPass);
                request.setAttribute("successMsg", "Mot de passe mis à jour avec succès.");
            } else if ("updatePatientProfile".equals(action) && user.getRole() == Role.PATIENT) {
                Long patientId = Long.parseLong(request.getParameter("patientId"));
                String cin = request.getParameter("cin");
                String firstName = request.getParameter("firstName");
                String lastName = request.getParameter("lastName");
                String dobStr = request.getParameter("dateOfBirth");
                LocalDate dob = (dobStr != null && !dobStr.isEmpty()) ? LocalDate.parse(dobStr) : null;
                Gender gender = request.getParameter("gender") != null ? Gender.valueOf(request.getParameter("gender")) : null;
                String address = request.getParameter("address");
                String phone = request.getParameter("phone");
                BloodGroup bloodGroup = request.getParameter("bloodGroup") != null ? BloodGroup.valueOf(request.getParameter("bloodGroup")) : null;

                patientService.updatePatientProfile(patientId, cin, firstName, lastName, dob, gender, address, phone, bloodGroup);
                request.setAttribute("successMsg", "Profil mis à jour avec succès.");
            }
        } catch (Exception e) {
            request.setAttribute("errorMsg", e.getMessage());
        }

        doGet(request, response);
    }
}
