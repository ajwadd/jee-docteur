<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.PatientDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Gestion Patients - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-users text-primary"></i> Gestion des Patients</h1>
            <p class="page-subtitle">Liste complète des patients inscrits dans la clinique</p>
        </div>
    </div>

    <div class="card">
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID Patient</th>
                        <th>CIN</th>
                        <th>Nom & Prénom</th>
                        <th>Email</th>
                        <th>Téléphone</th>
                        <th>Date de Naissance</th>
                        <th>Groupe Sanguin</th>
                        <th>Statut Compte</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<PatientDTO> patients = (List<PatientDTO>) request.getAttribute("patients");
                       if (patients != null && !patients.isEmpty()) {
                           for (PatientDTO p : patients) { %>
                            <tr>
                                <td>#<%= p.getId() %></td>
                                <td><strong><%= p.getCin() != null ? p.getCin() : "-" %></strong></td>
                                <td><strong><%= p.getFullName() %></strong></td>
                                <td><%= p.getEmail() %></td>
                                <td><%= p.getPhone() != null ? p.getPhone() : "-" %></td>
                                <td><%= p.getDateOfBirth() != null ? p.getDateOfBirth() : "-" %></td>
                                <td><span style="font-weight:700; color: var(--danger);"><%= p.getBloodGroup() != null ? p.getBloodGroup().getLabel() : "-" %></span></td>
                                <td>
                                    <span class="badge badge-<%= p.isActive() ? "active" : "inactive" %>">
                                        <%= p.isActive() ? "Actif" : "Désactivé" %>
                                    </span>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr><td colspan="8" style="text-align:center;">Aucun patient inscrit.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Administration des Patients</p>
</footer>

</body>
</html>
