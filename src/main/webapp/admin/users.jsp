<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.model.User,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Utilisateurs - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-id-card text-primary"></i> Gestion des Utilisateurs & Accès</h1>
            <p class="page-subtitle">Activer / Désactiver les comptes utilisateurs (Compte désactivé = connexion interdite)</p>
        </div>
    </div>

    <% String msg = request.getParameter("msg");
       if (msg != null) { %>
        <div class="alert alert-success"><i class="fa-solid fa-circle-check"></i> <%= msg %></div>
    <% } %>

    <div class="card">
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID User</th>
                        <th>Email</th>
                        <th>Rôle</th>
                        <th>Date de Création</th>
                        <th>Statut</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<User> users = (List<User>) request.getAttribute("users");
                       if (users != null && !users.isEmpty()) {
                           for (User u : users) { %>
                            <tr>
                                <td>#<%= u.getId() %></td>
                                <td><strong><%= u.getEmail() %></strong></td>
                                <td><span class="role-tag"><%= u.getRole().name() %></span></td>
                                <td><%= u.getCreatedAt() %></td>
                                <td>
                                    <span class="badge badge-<%= u.isActive() ? "active" : "inactive" %>">
                                        <%= u.isActive() ? "Actif" : "Désactivé (Accès interdit)" %>
                                    </span>
                                </td>
                                <td>
                                    <form action="${pageContext.request.contextPath}/admin/toggle-user" method="post" style="display:inline;">
                                        <input type="hidden" name="userId" value="<%= u.getId() %>">
                                        <% if (u.isActive()) { %>
                                            <button type="submit" class="btn btn-danger btn-sm"><i class="fa-solid fa-user-slash"></i> Désactiver</button>
                                        <% } else { %>
                                            <button type="submit" class="btn btn-primary btn-sm"><i class="fa-solid fa-user-check"></i> Réactiver</button>
                                        <% } %>
                                    </form>
                                </td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr><td colspan="6" style="text-align:center;">Aucun utilisateur.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Administration des accès</p>
</footer>

</body>
</html>
