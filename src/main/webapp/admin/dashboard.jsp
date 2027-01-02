<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AppointmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Administration - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-gauge-high text-primary"></i> Tableau de bord Administration</h1>
            <p class="page-subtitle">Vue globale des performances et de la gestion de la clinique</p>
        </div>
    </div>

    <div class="stats-grid">
        <div class="stat-card">
            <div>
                <div class="stat-val"><%= request.getAttribute("totalPatients") %></div>
                <div class="stat-lbl">Patients Enregistrés</div>
            </div>
            <div class="stat-icon"><i class="fa-solid fa-users"></i></div>
        </div>

        <div class="stat-card">
            <div>
                <div class="stat-val"><%= request.getAttribute("totalDoctors") %></div>
                <div class="stat-lbl">Médecins Actifs</div>
            </div>
            <div class="stat-icon" style="background: #e0f2fe; color: #0284c7;"><i class="fa-solid fa-user-doctor"></i></div>
        </div>

        <div class="stat-card">
            <div>
                <div class="stat-val"><%= request.getAttribute("totalAppointments") %></div>
                <div class="stat-lbl">Total Rendez-vous</div>
            </div>
            <div class="stat-icon" style="background: var(--warning-light); color: var(--warning);"><i class="fa-solid fa-calendar-check"></i></div>
        </div>

        <div class="stat-card">
            <div>
                <div class="stat-val"><%= request.getAttribute("totalDepartments") %></div>
                <div class="stat-lbl">Départements</div>
            </div>
            <div class="stat-icon" style="background: #f3e8ff; color: #9333ea;"><i class="fa-solid fa-hospital"></i></div>
        </div>
    </div>

    <div class="card">
        <div class="card-title"><i class="fa-solid fa-clock-rotate-left text-primary"></i> Activité Récente des Rendez-vous</div>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Date & Heure</th>
                        <th>Patient</th>
                        <th>Médecin</th>
                        <th>Spécialité</th>
                        <th>Statut</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<AppointmentDTO> apps = (List<AppointmentDTO>) request.getAttribute("recentAppointments");
                       if (apps != null && !apps.isEmpty()) {
                           for (AppointmentDTO app : apps) { %>
                            <tr>
                                <td>#<%= app.getId() %></td>
                                <td><%= app.getAppointmentDate() %> à <%= app.getStartTime() %></td>
                                <td><strong><%= app.getPatientName() %></strong></td>
                                <td><%= app.getDoctorName() %></td>
                                <td><%= app.getSpecialtyName() != null ? app.getSpecialtyName() : "-" %></td>
                                <td><span class="badge badge-<%= app.getStatus().name().toLowerCase() %>"><%= app.getStatus().getLabel() %></span></td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr><td colspan="6" style="text-align:center;">Aucune activité récente.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Administration globale</p>
</footer>

</body>
</html>
