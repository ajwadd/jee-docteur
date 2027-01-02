<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.model.User,com.clinicmanager.model.Role" %>
<%
    User user = (User) session.getAttribute("user");
    if (user != null) {
        if (user.getRole() == Role.ADMIN) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } else if (user.getRole() == Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/doctor/dashboard");
        } else if (user.getRole() == Role.STAFF) {
            response.sendRedirect(request.getContextPath() + "/staff/planning");
        } else {
            response.sendRedirect(request.getContextPath() + "/patient/dashboard");
        }
    } else {
        response.sendRedirect(request.getContextPath() + "/auth/login");
    }
%>
