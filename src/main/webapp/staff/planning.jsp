<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AppointmentDTO,com.clinicmanager.dto.DoctorDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Planning Staff - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-calendar text-primary"></i> Planning Global de la Clinique</h1>
            <p class="page-subtitle">Gestion de l'accueil, du planning des médecins et des consultations</p>
        </div>
    </div>

    <div class="card">
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Date & Heure</th>
                        <th>Patient</th>
                        <th>Téléphone</th>
                        <th>Médecin Traitant</th>
                        <th>Spécialité</th>
                        <th>Statut</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<AppointmentDTO> apps = (List<AppointmentDTO>) request.getAttribute("appointments");
                       if (apps != null && !apps.isEmpty()) {
                           for (AppointmentDTO app : apps) { %>
                            <tr>
                                <td><strong><%= app.getAppointmentDate() %></strong> à <%= app.getStartTime() %></td>
                                <td><strong><%= app.getPatientName() %></strong></td>
                                <td><%= app.getPatientPhone() != null ? app.getPatientPhone() : "-" %></td>
                                <td><%= app.getDoctorName() %></td>
                                <td><%= app.getSpecialtyName() != null ? app.getSpecialtyName() : "-" %></td>
                                <td><span class="badge badge-<%= app.getStatus().name().toLowerCase() %>"><%= app.getStatus().getLabel() %></span></td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr><td colspan="6" style="text-align:center;">Aucun rendez-vous dans le planning.</td></tr>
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
