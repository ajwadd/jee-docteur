<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AppointmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes Rendez-vous - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-calendar-check text-primary"></i> Mes Rendez-vous</h1>
            <p class="page-subtitle">Consultez l'état de l'ensemble de vos demandes de rendez-vous</p>
        </div>
        <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary">
            <i class="fa-solid fa-plus"></i> Réserver un créneau
        </a>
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
                        <th>N° ID</th>
                        <th>Date & Heure</th>
                        <th>Médecin Traitant</th>
                        <th>Spécialité</th>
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
                                <td><strong><%= app.getDoctorName() %></strong></td>
                                <td><%= app.getSpecialtyName() != null ? app.getSpecialtyName() : "-" %></td>
                                <td><%= app.getType().getLabel() %></td>
                                <td><%= app.getReason() != null ? app.getReason() : "Aucun motif" %></td>
                                <td>
                                    <span class="badge badge-<%= app.getStatus().name().toLowerCase() %>">
                                        <%= app.getStatus().getLabel() %>
                                    </span>
                                </td>
                                <td>
                                    <% if ("PLANNED".equals(app.getStatus().name())) { %>
                                        <form action="${pageContext.request.contextPath}/patient/cancel-appointment" method="post" style="display:inline;" onsubmit="return confirm('Annuler ce rendez-vous ? Attention: l\'annulation doit s\'effectuer au moins 12h à l\'avance.');">
                                            <input type="hidden" name="appointmentId" value="<%= app.getId() %>">
                                            <button type="submit" class="btn btn-danger btn-sm"><i class="fa-solid fa-ban"></i> Annuler</button>
                                        </form>
                                    <% } else { %>
                                        <span class="page-subtitle">-</span>
                                    <% } %>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr>
                            <td colspan="8" style="text-align: center; color: var(--text-muted); padding: 2rem;">
                                Vous n'avez aucun rendez-vous pour le moment.
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Suivi en temps réel des rendez-vous</p>
</footer>

</body>
</html>
