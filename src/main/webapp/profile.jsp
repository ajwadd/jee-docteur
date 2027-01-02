<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.PatientDTO,com.clinicmanager.model.Gender,com.clinicmanager.model.BloodGroup" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mon Profil - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-user-gear text-primary"></i> Mon Profil</h1>
            <p class="page-subtitle">Gérez vos informations personnelles et votre mot de passe</p>
        </div>
    </div>

    <% String successMsg = (String) request.getAttribute("successMsg");
       if (successMsg != null) { %>
        <div class="alert alert-success"><i class="fa-solid fa-circle-check"></i> <%= successMsg %></div>
    <% } %>
    <% String errorMsg = (String) request.getAttribute("errorMsg");
       if (errorMsg != null) { %>
        <div class="alert alert-danger"><i class="fa-solid fa-triangle-exclamation"></i> <%= errorMsg %></div>
    <% } %>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 2rem;">
        <% PatientDTO patient = (PatientDTO) request.getAttribute("patient");
           if (patient != null) { %>
            <div class="card">
                <div class="card-title"><i class="fa-solid fa-id-card text-primary"></i> Informations Personnelles</div>
                <form action="${pageContext.request.contextPath}/profile" method="post">
                    <input type="hidden" name="action" value="updatePatientProfile">
                    <input type="hidden" name="patientId" value="<%= patient.getId() %>">

                    <div class="form-group">
                        <label class="form-label">CIN</label>
                        <input type="text" name="cin" class="form-control" value="<%= patient.getCin() != null ? patient.getCin() : "" %>">
                    </div>

                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                        <div class="form-group">
                            <label class="form-label">Prénom</label>
                            <input type="text" name="firstName" class="form-control" value="<%= patient.getFirstName() %>" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">Nom</label>
                            <input type="text" name="lastName" class="form-control" value="<%= patient.getLastName() %>" required>
                        </div>
                    </div>

                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                        <div class="form-group">
                            <label class="form-label">Date de naissance</label>
                            <input type="date" name="dateOfBirth" class="form-control" value="<%= patient.getDateOfBirth() != null ? patient.getDateOfBirth() : "" %>">
                        </div>
                        <div class="form-group">
                            <label class="form-label">Genre</label>
                            <select name="gender" class="form-control">
                                <option value="">Sélectionner</option>
                                <% for (Gender g : Gender.values()) { %>
                                    <option value="<%= g.name() %>" <%= patient.getGender() == g ? "selected" : "" %>><%= g.getLabel() %></option>
                                <% } %>
                            </select>
                        </div>
                    </div>

                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                        <div class="form-group">
                            <label class="form-label">Téléphone</label>
                            <input type="text" name="phone" class="form-control" value="<%= patient.getPhone() != null ? patient.getPhone() : "" %>">
                        </div>
                        <div class="form-group">
                            <label class="form-label">Groupe Sanguin</label>
                            <select name="bloodGroup" class="form-control">
                                <option value="">Sélectionner</option>
                                <% for (BloodGroup bg : BloodGroup.values()) { %>
                                    <option value="<%= bg.name() %>" <%= patient.getBloodGroup() == bg ? "selected" : "" %>><%= bg.getLabel() %></option>
                                <% } %>
                            </select>
                        </div>
                    </div>

                    <div class="form-group">
                        <label class="form-label">Adresse</label>
                        <input type="text" name="address" class="form-control" value="<%= patient.getAddress() != null ? patient.getAddress() : "" %>">
                    </div>

                    <button type="submit" class="btn btn-primary"><i class="fa-solid fa-floppy-disk"></i> Enregistrer les modifications</button>
                </form>
            </div>
        <% } %>

        <div class="card">
            <div class="card-title"><i class="fa-solid fa-lock text-primary"></i> Modifier le Mot de passe</div>
            <form action="${pageContext.request.contextPath}/profile" method="post">
                <input type="hidden" name="action" value="changePassword">

                <div class="form-group">
                    <label class="form-label">Ancien mot de passe</label>
                    <input type="password" name="oldPassword" class="form-control" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Nouveau mot de passe (≥ 6 caractères)</label>
                    <input type="password" name="newPassword" class="form-control" minlength="6" required>
                </div>

                <button type="submit" class="btn btn-outline"><i class="fa-solid fa-key"></i> Mettre à jour le mot de passe</button>
            </form>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Système de Gestion Médicale Java EE multicouche</p>
</footer>

</body>
</html>
