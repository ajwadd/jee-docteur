package com.clinicmanager.controller;

import com.clinicmanager.model.Role;
import com.clinicmanager.model.User;
import com.clinicmanager.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = {"/auth/login", "/auth/register", "/auth/logout"})
public class AuthServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if ("/auth/logout".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/auth/login?msg=Vous+etes+deconnecte.");
            return;
        }

        if ("/auth/login".equals(path)) {
            request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
            return;
        }

        if ("/auth/register".equals(path)) {
            request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
            return;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if ("/auth/login".equals(path)) {
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            System.out.println("[DEBUG LOGIN] Email reçu: '" + email + "'");
            System.out.println("[DEBUG LOGIN] Password reçu: '" + (password != null ? password.length() + " chars" : "null") + "'");

            try {
                User user = authService.authenticate(email, password);
                System.out.println("[DEBUG LOGIN] Authentification réussie pour: " + user.getEmail() + " role=" + user.getRole());
                HttpSession session = request.getSession(true);
                session.setAttribute("user", user);

                // Redirect according to role
                if (user.getRole() == Role.ADMIN) {
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                } else if (user.getRole() == Role.DOCTOR) {
                    response.sendRedirect(request.getContextPath() + "/doctor/dashboard");
                } else if (user.getRole() == Role.STAFF) {
                    response.sendRedirect(request.getContextPath() + "/staff/planning");
                } else {
                    response.sendRedirect(request.getContextPath() + "/patient/dashboard");
                }
            } catch (Exception e) {
                System.err.println("[DEBUG LOGIN] ERREUR: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                e.printStackTrace();
                request.setAttribute("error", e.getMessage());
                request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
            }
            return;
        }

        if ("/auth/register".equals(path)) {
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String phone = request.getParameter("phone");
            String cin = request.getParameter("cin");

            try {
                User user = authService.registerPatient(email, password, firstName, lastName, phone, cin);
                HttpSession session = request.getSession(true);
                session.setAttribute("user", user);
                response.sendRedirect(request.getContextPath() + "/patient/dashboard?msg=Bienvenue+dans+votre+espace+patient.");
            } catch (Exception e) {
                request.setAttribute("error", e.getMessage());
                request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
            }
        }
    }
}
