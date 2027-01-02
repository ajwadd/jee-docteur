<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.PatientDTO,com.clinicmanager.dto.AppointmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Espace Patient - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <% PatientDTO patient = (PatientDTO) request.getAttribute("patient"); %>
    <div class="page-header">
        <div>
            <h1 class="page-title">Bienvenue, <%= patient != null ? patient.getFirstName() : "Patient" %> 👋</h1>
            <p class="page-subtitle">Gérez vos rendez-vous et votre dossier médical en toute simplicité</p>
        </div>
        <a href="${pageContext.request.contextPath}/patient/book-appointment" class="btn btn-primary">
            <i class="fa-solid fa-plus"></i> Nouveau Rendez-vous
        </a>
    </div>

    <% String msg = request.getParameter("msg");
       if (msg != null) { %>
        <div class="alert alert-success"><i class="fa-solid fa-circle-check"></i> <%= msg %></div>
    <% } %>

    <div class="stats-grid">
        <div class="stat-card">
            <div>
                <div class="stat-val"><%= request.getAttribute("plannedCount") %></div>
                <div class="stat-lbl">Rendez-vous à venir</div>
            </div>
            <div class="stat-icon"><i class="fa-solid fa-calendar-day"></i></div>
        </div>

        <div class="stat-card">
            <div>
                <div class="stat-val"><%= request.getAttribute("doneCount") %></div>
                <div class="stat-lbl">Consultations effectuées</div>
            </div>
            <div class="stat-icon" style="background: var(--success-light); color: var(--success);"><i class="fa-solid fa-circle-check"></i></div>
        </div>

        <div class="stat-card">
            <div>
                <div class="stat-val"><%= patient != null && patient.getBloodGroup() != null ? patient.getBloodGroup().getLabel() : "Non renseigné" %></div>
                <div class="stat-lbl">Groupe Sanguin</div>
            </div>
            <div class="stat-icon" style="background: var(--danger-light); color: var(--danger);"><i class="fa-solid fa-droplet"></i></div>
        </div>
    </div>

    <div class="card">
        <div class="card-title">
            <span><i class="fa-solid fa-calendar-week text-primary"></i> Prochains Rendez-vous</span>
            <a href="${pageContext.request.contextPath}/patient/my-appointments" class="btn btn-outline btn-sm">Voir tout</a>
        </div>

        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Date & Heure</th>
                        <th>Médecin</th>
                        <th>Spécialité</th>
                        <th>Type</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<AppointmentDTO> apps = (List<AppointmentDTO>) request.getAttribute("appointments");
                       if (apps != null && !apps.isEmpty()) {
                           for (AppointmentDTO app : apps) { %>
                            <tr>
                                <td><strong><%= app.getAppointmentDate() %></strong> à <%= app.getStartTime() %></td>
                                <td><%= app.getDoctorName() %></td>
                                <td><%= app.getSpecialtyName() != null ? app.getSpecialtyName() : "-" %></td>
                                <td><%= app.getType().getLabel() %></td>
                                <td>
                                    <span class="badge badge-<%= app.getStatus().name().toLowerCase() %>">
                                        <%= app.getStatus().getLabel() %>
                                    </span>
                                </td>
                                <td>
                                    <% if ("PLANNED".equals(app.getStatus().name())) { %>
                                        <form action="${pageContext.request.contextPath}/patient/cancel-appointment" method="post" style="display:inline;" onsubmit="return confirm('Êtes-vous sûr de vouloir annuler ce rendez-vous ?');">
                                            <input type="hidden" name="appointmentId" value="<%= app.getId() %>">
                                            <button type="submit" class="btn btn-danger btn-sm"><i class="fa-solid fa-xmark"></i> Annuler</button>
                                        </form>
                                    <% } else { %>
                                        <span class="page-subtitle">-</span>
                                    <% } %>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr>
                            <td colspan="6" style="text-align: center; color: var(--text-muted); padding: 2rem;">
                                Aucune consultation prévue pour le moment.
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Application Web Java EE multicouche</p>
</footer>

</body>
</html>
