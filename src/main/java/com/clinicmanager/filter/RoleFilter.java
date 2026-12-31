package com.clinicmanager.filter;

import com.clinicmanager.model.Role;
import com.clinicmanager.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {"/admin/*", "/doctor/*", "/patient/*", "/staff/*"})
public class RoleFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/auth/login");
            return;
        }

        String uri = httpRequest.getRequestURI();

        if (uri.contains("/admin/") && user.getRole() != Role.ADMIN) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé. Rôle ADMIN requis.");
            return;
        }

        if (uri.contains("/doctor/") && user.getRole() != Role.DOCTOR && user.getRole() != Role.ADMIN) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé. Rôle DOCTOR requis.");
            return;
        }

        if (uri.contains("/patient/") && user.getRole() != Role.PATIENT && user.getRole() != Role.ADMIN && user.getRole() != Role.STAFF) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé. Rôle PATIENT requis.");
            return;
        }

        if (uri.contains("/staff/") && user.getRole() != Role.STAFF && user.getRole() != Role.ADMIN) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé. Rôle STAFF requis.");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
