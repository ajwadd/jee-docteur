<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.DoctorDTO,com.clinicmanager.dto.DepartmentDTO,com.clinicmanager.dto.SpecialtyDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Gestion Médecins - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-user-doctor text-primary"></i> Gestion des Médecins</h1>
            <p class="page-subtitle">Création et administration des comptes du corps médical</p>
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
        <div class="card-title"><i class="fa-solid fa-user-plus text-primary"></i> Ajouter un Nouveau Médecin</div>
        <form action="${pageContext.request.contextPath}/admin/create-doctor" method="post">
            <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 1rem;">
                <div class="form-group">
                    <label class="form-label">Matricule Unique</label>
                    <input type="text" name="matricule" class="form-control" placeholder="Ex: DOC-004" required>
                </div>
                <div class="form-group">
                    <label class="form-label">Prénom</label>
                    <input type="text" name="firstName" class="form-control" placeholder="Prénom" required>
                </div>
                <div class="form-group">
                    <label class="form-label">Nom</label>
                    <input type="text" name="lastName" class="form-control" placeholder="Nom" required>
                </div>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 1rem;">
                <div class="form-group">
                    <label class="form-label">Titre</label>
                    <input type="text" name="title" class="form-control" placeholder="Dr. / Prof.">
                </div>
                <div class="form-group">
                    <label class="form-label">Email</label>
                    <input type="email" name="email" class="form-control" placeholder="medecin@clinic.com" required>
                </div>
                <div class="form-group">
                    <label class="form-label">Mot de passe</label>
                    <input type="password" name="password" class="form-control" required placeholder="••••••••">
                </div>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 1rem;">
                <div class="form-group">
                    <label class="form-label">Téléphone</label>
                    <input type="text" name="phone" class="form-control" placeholder="0612345678">
                </div>
                <div class="form-group">
                    <label class="form-label">Département</label>
                    <select name="departmentId" class="form-control" required>
                        <option value="">Sélectionner Département</option>
                        <% List<DepartmentDTO> depts = (List<DepartmentDTO>) request.getAttribute("departments");
                           if (depts != null) {
                               for (DepartmentDTO d : depts) { %>
                                <option value="<%= d.getId() %>"><%= d.getName() %></option>
                        <%     }
                           } %>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label">Spécialité</label>
                    <select name="specialtyId" class="form-control" required>
                        <option value="">Sélectionner Spécialité</option>
                        <% List<SpecialtyDTO> specs = (List<SpecialtyDTO>) request.getAttribute("specialties");
                           if (specs != null) {
                               for (SpecialtyDTO s : specs) { %>
                                <option value="<%= s.getId() %>"><%= s.getName() %></option>
                        <%     }
                           } %>
                    </select>
                </div>
            </div>

            <button type="submit" class="btn btn-primary"><i class="fa-solid fa-plus"></i> Créer le Compte Médecin</button>
        </form>
    </div>

    <div class="card">
        <div class="card-title"><i class="fa-solid fa-user-doctor text-primary"></i> Corps Médical Enregistré</div>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Matricule</th>
                        <th>Nom & Prénom</th>
                        <th>Email</th>
                        <th>Téléphone</th>
                        <th>Spécialité</th>
                        <th>Département</th>
                        <th>Statut</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<DoctorDTO> doctors = (List<DoctorDTO>) request.getAttribute("doctors");
                       if (doctors != null && !doctors.isEmpty()) {
                           for (DoctorDTO d : doctors) { %>
                            <tr>
                                <td><strong><%= d.getMatricule() %></strong></td>
                                <td><strong><%= d.getFullName() %></strong></td>
                                <td><%= d.getEmail() %></td>
                                <td><%= d.getPhone() != null ? d.getPhone() : "-" %></td>
                                <td><span style="font-weight:700; color: var(--primary);"><%= d.getSpecialtyName() != null ? d.getSpecialtyName() : "-" %></span></td>
                                <td><%= d.getDepartmentName() != null ? d.getDepartmentName() : "-" %></td>
                                <td>
                                    <span class="badge badge-<%= d.isActive() ? "active" : "inactive" %>">
                                        <%= d.isActive() ? "Actif" : "Inactif" %>
                                    </span>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr><td colspan="7" style="text-align:center;">Aucun médecin enregistré.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Administration Médecins</p>
</footer>

</body>
</html>
