<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AppointmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Suivi Rendez-vous STAFF - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-list-check text-primary"></i> Suivi des Rendez-vous</h1>
            <p class="page-subtitle">Accueil et orientation des patients en clinique</p>
        </div>
    </div>

    <div class="card">
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>N° ID</th>
                        <th>Date & Heure</th>
                        <th>Patient</th>
                        <th>Téléphone</th>
                        <th>Médecin</th>
                        <th>Motif</th>
                        <th>Statut</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<AppointmentDTO> apps = (List<AppointmentDTO>) request.getAttribute("appointments");
                       if (apps != null && !apps.isEmpty()) {
                           for (AppointmentDTO app : apps) { %>
                            <tr>
                                <td>#<%= app.getId() %></td>
                                <td><strong><%= app.getAppointmentDate() %></strong> (<%= app.getStartTime() %> - <%= app.getEndTime() %>)</td>
                                <td><strong><%= app.getPatientName() %></strong></td>
                                <td><%= app.getPatientPhone() != null ? app.getPatientPhone() : "-" %></td>
                                <td><%= app.getDoctorName() %></td>
                                <td><%= app.getReason() != null ? app.getReason() : "-" %></td>
                                <td><span class="badge badge-<%= app.getStatus().name().toLowerCase() %>"><%= app.getStatus().getLabel() %></span></td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr><td colspan="7" style="text-align:center;">Aucun rendez-vous.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Espace STAFF</p>
</footer>

</body>
</html>
