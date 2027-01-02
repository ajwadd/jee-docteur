<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AppointmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mon Agenda - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-calendar-days text-primary"></i> Mon Agenda Médical</h1>
            <p class="page-subtitle">Gestion et suivi des consultations patients</p>
        </div>
    </div>

    <% String msg = request.getParameter("msg");
       if (msg != null) { %>
        <div class="alert alert-success"><i class="fa-solid fa-circle-check"></i> <%= msg %></div>
    <% } %>

    <% String error = request.getParameter("error");
       if (error != null) { %>
        <div class="alert alert-danger"><i class="fa-solid fa-triangle-exclamation"></i> <%= error %></div>
    <% } %>

    <div class="card">
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Rdv ID</th>
                        <th>Date & Horaires</th>
                        <th>Patient</th>
                        <th>Téléphone</th>
                        <th>Type</th>
                        <th>Motif</th>
                        <th>Statut</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<AppointmentDTO> apps = (List<AppointmentDTO>) request.getAttribute("appointments");
                       if (apps != null && !apps.isEmpty()) {
                           for (AppointmentDTO app : apps) { %>
                            <tr>
                                <td>#<%= app.getId() %></td>
                                <td><strong><%= app.getAppointmentDate() %></strong><br><small><%= app.getStartTime() %> - <%= app.getEndTime() %></small></td>
                                <td><strong><%= app.getPatientName() %></strong></td>
                                <td><%= app.getPatientPhone() != null ? app.getPatientPhone() : "-" %></td>
                                <td><%= app.getType().getLabel() %></td>
                                <td><%= app.getReason() != null ? app.getReason() : "-" %></td>
                                <td>
                                    <span class="badge badge-<%= app.getStatus().name().toLowerCase() %>">
                                        <%= app.getStatus().getLabel() %>
                                    </span>
                                </td>
                                <td>
                                    <% if ("PLANNED".equals(app.getStatus().name())) { %>
                                        <form action="${pageContext.request.contextPath}/doctor/complete-appointment" method="post" style="display:inline;">
                                            <input type="hidden" name="appointmentId" value="<%= app.getId() %>">
                                            <button type="submit" class="btn btn-primary btn-sm"><i class="fa-solid fa-check"></i> Terminer</button>
                                        </form>
                                    <% } else if ("DONE".equals(app.getStatus().name())) { %>
                                        <a href="${pageContext.request.contextPath}/doctor/medical-notes" class="btn btn-outline btn-sm"><i class="fa-solid fa-notes-medical"></i> Note</a>
                                    <% } %>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr>
                            <td colspan="8" style="text-align: center; color: var(--text-muted); padding: 2rem;">
                                Aucun rendez-vous répertorié.
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Agenda Médical</p>
</footer>

</body>
</html>
