<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AppointmentDTO,com.clinicmanager.dto.MedicalNoteDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Historique Médical - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-file-medical text-primary"></i> Historique & Compte-Rendus</h1>
            <p class="page-subtitle">Consultez vos comptes-rendus de consultations et notes médicales certifiées</p>
        </div>
    </div>

    <div class="card">
        <div class="card-title"><i class="fa-solid fa-notes-medical text-primary"></i> Notes Médicales Certifiées</div>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Date de Rédaction</th>
                        <th>Médecin Traitant</th>
                        <th>Diagnostic</th>
                        <th>Détails & Compte-Rendu</th>
                        <th>Statut Document</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<MedicalNoteDTO> notes = (List<MedicalNoteDTO>) request.getAttribute("notes");
                       if (notes != null && !notes.isEmpty()) {
                           for (MedicalNoteDTO note : notes) { %>
                            <tr>
                                <td><%= note.getCreatedAt() %></td>
                                <td><strong><%= note.getDoctorName() %></strong></td>
                                <td><span style="font-weight: 700; color: var(--primary);"><%= note.getDiagnosis() %></span></td>
                                <td><%= note.getContent() %></td>
                                <td>
                                    <span class="badge badge-done">
                                        <i class="fa-solid fa-lock"></i> CERTIFIÉ LECTURE SEULE
                                    </span>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr>
                            <td colspan="5" style="text-align: center; color: var(--text-muted); padding: 2rem;">
                                Aucune note médicale enregistrée pour le moment.
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Dossier médical patient sécurisé</p>
</footer>

</body>
</html>
