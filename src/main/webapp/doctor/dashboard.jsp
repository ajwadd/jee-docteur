<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.DoctorDTO,com.clinicmanager.dto.AppointmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Espace Médecin - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <% DoctorDTO doctor = (DoctorDTO) request.getAttribute("doctor"); %>
    <div class="page-header">
        <div>
            <h1 class="page-title">Bonjour, <%= doctor != null ? doctor.getFullName() : "Docteur" %> 🩺</h1>
            <p class="page-subtitle">Spécialité : <%= doctor != null && doctor.getSpecialtyName() != null ? doctor.getSpecialtyName() : "Généraliste" %> | Matricule : <%= doctor != null ? doctor.getMatricule() : "" %></p>
        </div>
        <a href="${pageContext.request.contextPath}/doctor/availabilities" class="btn btn-primary">
            <i class="fa-solid fa-clock"></i> Gérer mes Disponibilités
        </a>
    </div>

    <div class="stats-grid">
        <div class="stat-card">
            <div>
                <div class="stat-val"><%= request.getAttribute("plannedCount") %></div>
                <div class="stat-lbl">Consultations à venir</div>
            </div>
            <div class="stat-icon"><i class="fa-solid fa-calendar-check"></i></div>
        </div>

        <div class="stat-card">
            <div>
                <div class="stat-val"><%= request.getAttribute("doneCount") %></div>
                <div class="stat-lbl">Consultations réalisées</div>
            </div>
            <div class="stat-icon" style="background: var(--success-light); color: var(--success);"><i class="fa-solid fa-user-check"></i></div>
        </div>
    </div>

    <div class="card">
        <div class="card-title">
            <span><i class="fa-solid fa-user-clock text-primary"></i> Agenda des consultations</span>
            <a href="${pageContext.request.contextPath}/doctor/agenda" class="btn btn-outline btn-sm">Vue complète</a>
        </div>

        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Heure</th>
                        <th>Patient</th>
                        <th>Téléphone</th>
                        <th>Type</th>
                        <th>Motif</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<AppointmentDTO> apps = (List<AppointmentDTO>) request.getAttribute("appointments");
                       if (apps != null && !apps.isEmpty()) {
                           for (AppointmentDTO app : apps) { %>
                            <tr>
                                <td><strong><%= app.getAppointmentDate() %></strong><br><%= app.getStartTime() %> - <%= app.getEndTime() %></td>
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
                                            <button type="submit" class="btn btn-primary btn-sm"><i class="fa-solid fa-check"></i> Marquer Terminé</button>
                                        </form>
                                    <% } else if ("DONE".equals(app.getStatus().name())) { %>
                                        <a href="${pageContext.request.contextPath}/doctor/medical-notes" class="btn btn-outline btn-sm"><i class="fa-solid fa-pen-to-square"></i> Note Médicale</a>
                                    <% } %>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr>
                            <td colspan="7" style="text-align: center; color: var(--text-muted); padding: 2rem;">
                                Aucun rendez-vous programmé.
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Espace Professionnel de Santé</p>
</footer>

</body>
</html>
