<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.DepartmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Départements - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-hospital text-primary"></i> Départements Cliniques</h1>
            <p class="page-subtitle">Gestion de la structure et des services hospitaliers</p>
        </div>
    </div>

    <% String msg = request.getParameter("msg");
       if (msg != null) { %>
        <div class="alert alert-success"><i class="fa-solid fa-circle-check"></i> <%= msg %></div>
    <% } %>

    <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 2rem;">
        <div class="card">
            <div class="card-title"><i class="fa-solid fa-plus text-primary"></i> Ajouter un Département</div>
            <form action="${pageContext.request.contextPath}/admin/create-department" method="post">
                <div class="form-group">
                    <label class="form-label">Nom du Département</label>
                    <input type="text" name="name" class="form-control" placeholder="Ex: Chirurgie, Urgences..." required>
                </div>
                <div class="form-group">
                    <label class="form-label">Description</label>
                    <textarea name="description" class="form-control" placeholder="Description du service..."></textarea>
                </div>
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-floppy-disk"></i> Créer Département</button>
            </form>
        </div>

        <div class="card">
            <div class="card-title"><i class="fa-solid fa-list text-primary"></i> Liste des Départements</div>
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nom</th>
                            <th>Description</th>
                            <th>Spécialités rattachées</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% List<DepartmentDTO> depts = (List<DepartmentDTO>) request.getAttribute("departments");
                           if (depts != null && !depts.isEmpty()) {
                               for (DepartmentDTO d : depts) { %>
                                <tr>
                                    <td>#<%= d.getId() %></td>
                                    <td><strong><%= d.getName() %></strong></td>
                                    <td><%= d.getDescription() != null ? d.getDescription() : "-" %></td>
                                    <td><span class="badge badge-planned"><%= d.getSpecialtyCount() %> spécialités</span></td>
                                </tr>
                        <%     }
                           } else { %>
                            <tr><td colspan="4" style="text-align:center;">Aucun département.</td></tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Départements</p>
</footer>

</body>
</html>
