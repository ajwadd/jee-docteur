package com.clinicmanager.controller;

import com.clinicmanager.dto.DepartmentDTO;
import com.clinicmanager.dto.DoctorDTO;
import com.clinicmanager.dto.PatientDTO;
import com.clinicmanager.dto.SpecialtyDTO;
import com.clinicmanager.model.User;
import com.clinicmanager.repository.UserRepository;
import com.clinicmanager.service.AppointmentService;
import com.clinicmanager.service.DepartmentService;
import com.clinicmanager.service.DoctorService;
import com.clinicmanager.service.PatientService;
import com.clinicmanager.service.SpecialtyService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {
        "/admin/dashboard",
        "/admin/patients",
        "/admin/doctors",
        "/admin/specialties",
        "/admin/departments",
        "/admin/users",
        "/admin/create-doctor",
        "/admin/create-department",
        "/admin/create-specialty",
        "/admin/toggle-user"
})
public class AdminServlet extends HttpServlet {

    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final DepartmentService departmentService = new DepartmentService();
    private final SpecialtyService specialtyService = new SpecialtyService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final UserRepository userRepository = new UserRepository();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/dashboard":
                request.setAttribute("totalPatients", patientService.getAllPatients().size());
                request.setAttribute("totalDoctors", doctorService.getAllDoctors().size());
                request.setAttribute("totalAppointments", appointmentService.getAllAppointments().size());
                request.setAttribute("totalDepartments", departmentService.getAllDepartments().size());
                request.setAttribute("recentAppointments", appointmentService.getAllAppointments());
                request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
                break;

            case "/admin/patients":
                List<PatientDTO> patients = patientService.getAllPatients();
                request.setAttribute("patients", patients);
                request.getRequestDispatcher("/admin/patients.jsp").forward(request, response);
                break;

            case "/admin/doctors":
                List<DoctorDTO> doctors = doctorService.getAllDoctors();
                List<DepartmentDTO> departments = departmentService.getAllDepartments();
                List<SpecialtyDTO> specialties = specialtyService.getAllSpecialties();
                request.setAttribute("doctors", doctors);
                request.setAttribute("departments", departments);
                request.setAttribute("specialties", specialties);
                request.getRequestDispatcher("/admin/doctors.jsp").forward(request, response);
                break;

            case "/admin/departments":
                request.setAttribute("departments", departmentService.getAllDepartments());
                request.getRequestDispatcher("/admin/departments.jsp").forward(request, response);
                break;

            case "/admin/specialties":
                request.setAttribute("specialties", specialtyService.getAllSpecialties());
                request.setAttribute("departments", departmentService.getAllDepartments());
                request.getRequestDispatcher("/admin/specialties.jsp").forward(request, response);
                break;

            case "/admin/users":
                List<User> users = userRepository.findAll();
                request.setAttribute("users", users);
                request.getRequestDispatcher("/admin/users.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        try {
            if ("/admin/create-doctor".equals(path)) {
                String email = request.getParameter("email");
                String password = request.getParameter("password");
                String matricule = request.getParameter("matricule");
                String firstName = request.getParameter("firstName");
                String lastName = request.getParameter("lastName");
                String title = request.getParameter("title");
                String phone = request.getParameter("phone");
                Long specialtyId = Long.parseLong(request.getParameter("specialtyId"));
                Long departmentId = Long.parseLong(request.getParameter("departmentId"));

                doctorService.createDoctor(email, password, matricule, firstName, lastName, title, phone, specialtyId, departmentId);
                response.sendRedirect(request.getContextPath() + "/admin/doctors?msg=Medecin+cree+avec+succes.");
                return;
            }

            if ("/admin/create-department".equals(path)) {
                String name = request.getParameter("name");
                String description = request.getParameter("description");
                departmentService.createDepartment(name, description);
                response.sendRedirect(request.getContextPath() + "/admin/departments?msg=Departement+cree.");
                return;
            }

            if ("/admin/create-specialty".equals(path)) {
                String name = request.getParameter("name");
                String description = request.getParameter("description");
                Long departmentId = Long.parseLong(request.getParameter("departmentId"));
                specialtyService.createSpecialty(name, description, departmentId);
                response.sendRedirect(request.getContextPath() + "/admin/specialties?msg=Specialite+creee.");
                return;
            }

            if ("/admin/toggle-user".equals(path)) {
                Long userId = Long.parseLong(request.getParameter("userId"));
                User u = userRepository.findById(userId).orElseThrow();
                try {
                    com.clinicmanager.util.JPAUtil.beginTransaction();
                    u.setActive(!u.isActive());
                    userRepository.save(u);
                    com.clinicmanager.util.JPAUtil.commit();
                } catch (Exception ex) {
                    com.clinicmanager.util.JPAUtil.rollback();
                    throw ex;
                }
                response.sendRedirect(request.getContextPath() + "/admin/users?msg=Statut+utilisateur+mis+a+jour.");
                return;
            }
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + path + "?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
        }
    }
}
