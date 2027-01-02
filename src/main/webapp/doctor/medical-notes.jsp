<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AppointmentDTO,com.clinicmanager.dto.MedicalNoteDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Notes Médicales - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-notes-medical text-primary"></i> Notes Médicales & Diagnostics</h1>
            <p class="page-subtitle">Rédigez et validez les comptes-rendus des consultations effectuées</p>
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
        <div class="card-title"><i class="fa-solid fa-pen-nib text-primary"></i> Rédiger une Note Médicale (Consultations TERMINEES)</div>
        <form action="${pageContext.request.contextPath}/doctor/save-note" method="post">
            <div class="form-group">
                <label class="form-label" for="appointmentId">Sélectionner le Rendez-vous achevé</label>
                <select id="appointmentId" name="appointmentId" class="form-control" required>
                    <option value="">Sélectionner une consultation...</option>
                    <% List<AppointmentDTO> apps = (List<AppointmentDTO>) request.getAttribute("appointments");
                       if (apps == null) apps = (List<AppointmentDTO>) session.getAttribute("doctorAppointments");
                       // Fetch done appointments
                       com.clinicmanager.service.AppointmentService appService = new com.clinicmanager.service.AppointmentService();
                       com.clinicmanager.dto.DoctorDTO doc = (com.clinicmanager.dto.DoctorDTO) request.getAttribute("doctor");
                       List<AppointmentDTO> doneApps = appService.getDoctorAppointments(doc.getId()).stream()
                               .filter(a -> "DONE".equals(a.getStatus().name()))
                               .collect(java.util.stream.Collectors.toList());

                       for (AppointmentDTO doneApp : doneApps) { %>
                        <option value="<%= doneApp.getId() %>">
                            #<%= doneApp.getId() %> - <%= doneApp.getPatientName() %> (<%= doneApp.getAppointmentDate() %> à <%= doneApp.getStartTime() %>) <%= doneApp.isHasMedicalNote() ? "[Note existante]" : "" %>
                        </option>
                    <% } %>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label" for="diagnosis">Diagnostic principal</label>
                <input type="text" id="diagnosis" name="diagnosis" class="form-control" placeholder="Ex: Rhinopharyngite aiguë, HTA équilibrée..." required>
            </div>

            <div class="form-group">
                <label class="form-label" for="content">Contenu & Observations médicales</label>
                <textarea id="content" name="content" class="form-control" placeholder="Observations, examen clinique, prescriptions..." required></textarea>
            </div>

            <div class="form-group" style="display: flex; align-items: center; gap: 0.5rem;">
                <input type="checkbox" id="validateAndLock" name="validateAndLock" value="true">
                <label for="validateAndLock" style="font-weight: 600; font-size: 0.9rem; color: var(--dark);">
                    Valider et verrouiller la note (Devient définitif et READ ONLY)
                </label>
            </div>

            <button type="submit" class="btn btn-primary"><i class="fa-solid fa-floppy-disk"></i> Enregistrer la Note</button>
        </form>
    </div>

    <div class="card">
        <div class="card-title"><i class="fa-solid fa-folder-closed text-primary"></i> Notes Médicales Enregistrées</div>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>N° Note</th>
                        <th>Rdv ID</th>
                        <th>Patient</th>
                        <th>Diagnostic</th>
                        <th>Observations</th>
                        <th>Date Création</th>
                        <th>Statut</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<MedicalNoteDTO> notes = (List<MedicalNoteDTO>) request.getAttribute("notes");
                       if (notes != null && !notes.isEmpty()) {
                           for (MedicalNoteDTO note : notes) { %>
                            <tr>
                                <td>#<%= note.getId() %></td>
                                <td>#<%= note.getAppointmentId() %></td>
                                <td><strong><%= note.getPatientName() %></strong></td>
                                <td><span style="font-weight:700; color: var(--primary);"><%= note.getDiagnosis() %></span></td>
                                <td><%= note.getContent() %></td>
                                <td><%= note.getCreatedAt() %></td>
                                <td>
                                    <% if (note.isLocked()) { %>
                                        <span class="badge badge-done"><i class="fa-solid fa-lock"></i> VERROUILLÉE (READ ONLY)</span>
                                    <% } else { %>
                                        <span class="badge badge-planned"><i class="fa-solid fa-lock-open"></i> BROUILLON</span>
                                    <% } %>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr><td colspan="7" style="text-align:center; color: var(--text-muted); padding: 2rem;">Aucune note enregistrée.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Notes et dossier médical</p>
</footer>

</body>
</html>
