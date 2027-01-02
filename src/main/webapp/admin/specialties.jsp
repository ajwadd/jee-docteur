<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.SpecialtyDTO,com.clinicmanager.dto.DepartmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Spécialités - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-stethoscope text-primary"></i> Spécialités Médicales</h1>
            <p class="page-subtitle">Gestion et rattachement des spécialités aux départements</p>
        </div>
    </div>

    <% String msg = request.getParameter("msg");
       if (msg != null) { %>
        <div class="alert alert-success"><i class="fa-solid fa-circle-check"></i> <%= msg %></div>
    <% } %>

    <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 2rem;">
        <div class="card">
            <div class="card-title"><i class="fa-solid fa-plus text-primary"></i> Ajouter une Spécialité</div>
            <form action="${pageContext.request.contextPath}/admin/create-specialty" method="post">
                <div class="form-group">
                    <label class="form-label">Nom de la Spécialité</label>
                    <input type="text" name="name" class="form-control" placeholder="Ex: Cardiologie, Dermatologie..." required>
                </div>
                <div class="form-group">
                    <label class="form-label">Département d'appartenance</label>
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
                    <label class="form-label">Description</label>
                    <textarea name="description" class="form-control" placeholder="Description de la spécialité..."></textarea>
                </div>
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-floppy-disk"></i> Créer Spécialité</button>
            </form>
        </div>

        <div class="card">
            <div class="card-title"><i class="fa-solid fa-list text-primary"></i> Liste des Spécialités</div>
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Spécialité</th>
                            <th>Département</th>
                            <th>Description</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% List<SpecialtyDTO> specs = (List<SpecialtyDTO>) request.getAttribute("specialties");
                           if (specs != null && !specs.isEmpty()) {
                               for (SpecialtyDTO s : specs) { %>
                                <tr>
                                    <td>#<%= s.getId() %></td>
                                    <td><strong style="color: var(--primary);"><%= s.getName() %></strong></td>
                                    <td><strong><%= s.getDepartmentName() != null ? s.getDepartmentName() : "-" %></strong></td>
                                    <td><%= s.getDescription() != null ? s.getDescription() : "-" %></td>
                                </tr>
                        <%     }
                           } else { %>
                            <tr><td colspan="4" style="text-align:center;">Aucune spécialité.</td></tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Spécialités</p>
</footer>

</body>
</html>
