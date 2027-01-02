<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.model.User,com.clinicmanager.model.Role" %>
<%
    User currentUser = (User) session.getAttribute("user");
    String currentPath = request.getServletPath();
%>
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="navbar-brand">
        <i class="fa-solid fa-hospital-user"></i> ClinicManager
    </a>

    <ul class="nav-links">
        <% if (currentUser != null) { %>
            <% if (currentUser.getRole() == Role.PATIENT) { %>
                <li><a href="${pageContext.request.contextPath}/patient/dashboard" class="nav-link <%= "/patient/dashboard".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-chart-line"></i> Tableau de bord</a></li>
                <li><a href="${pageContext.request.contextPath}/patient/book-appointment" class="nav-link <%= "/patient/book-appointment".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-calendar-plus"></i> Prendre Rendez-vous</a></li>
                <li><a href="${pageContext.request.contextPath}/patient/my-appointments" class="nav-link <%= "/patient/my-appointments".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-calendar-check"></i> Mes Rendez-vous</a></li>
                <li><a href="${pageContext.request.contextPath}/patient/history" class="nav-link <%= "/patient/history".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-file-medical"></i> Historique</a></li>
            <% } else if (currentUser.getRole() == Role.DOCTOR) { %>
                <li><a href="${pageContext.request.contextPath}/doctor/dashboard" class="nav-link <%= "/doctor/dashboard".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-chart-line"></i> Tableau de bord</a></li>
                <li><a href="${pageContext.request.contextPath}/doctor/agenda" class="nav-link <%= "/doctor/agenda".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-calendar-days"></i> Mon Agenda</a></li>
                <li><a href="${pageContext.request.contextPath}/doctor/availabilities" class="nav-link <%= "/doctor/availabilities".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-clock"></i> Mes Disponibilités</a></li>
                <li><a href="${pageContext.request.contextPath}/doctor/medical-notes" class="nav-link <%= "/doctor/medical-notes".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-notes-medical"></i> Notes Médicales</a></li>
            <% } else if (currentUser.getRole() == Role.ADMIN) { %>
                <li><a href="${pageContext.request.contextPath}/admin/dashboard" class="nav-link <%= "/admin/dashboard".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-gauge-high"></i> Dashboard</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/patients" class="nav-link <%= "/admin/patients".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-users"></i> Patients</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/doctors" class="nav-link <%= "/admin/doctors".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-user-doctor"></i> Médecins</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/departments" class="nav-link <%= "/admin/departments".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-hospital"></i> Départements</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/specialties" class="nav-link <%= "/admin/specialties".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-stethoscope"></i> Spécialités</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/users" class="nav-link <%= "/admin/users".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-id-card"></i> Utilisateurs</a></li>
            <% } else if (currentUser.getRole() == Role.STAFF) { %>
                <li><a href="${pageContext.request.contextPath}/staff/planning" class="nav-link <%= "/staff/planning".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-calendar"></i> Planning</a></li>
                <li><a href="${pageContext.request.contextPath}/staff/appointments" class="nav-link <%= "/staff/appointments".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-list-check"></i> Rendez-vous</a></li>
                <li><a href="${pageContext.request.contextPath}/staff/rescheduling" class="nav-link <%= "/staff/rescheduling".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-clock-rotate-left"></i> Replanification</a></li>
                <li><a href="${pageContext.request.contextPath}/staff/waiting-list" class="nav-link <%= "/staff/waiting-list".equals(currentPath) ? "active" : "" %>"><i class="fa-solid fa-users-rectangle"></i> Liste d'attente</a></li>
            <% } %>

            <li>
                <div class="user-badge">
                    <i class="fa-solid fa-circle-user"></i> <%= currentUser.getEmail() %>
                    <span class="role-tag"><%= currentUser.getRole().name() %></span>
                </div>
            </li>
            <li><a href="${pageContext.request.contextPath}/profile" class="nav-link" title="Mon Profil"><i class="fa-solid fa-gear"></i></a></li>
            <li><a href="${pageContext.request.contextPath}/auth/logout" class="btn btn-outline btn-sm" title="Déconnexion"><i class="fa-solid fa-power-off"></i></a></li>
        <% } %>
    </ul>
</nav>
