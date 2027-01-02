<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="auth-wrapper">

<div class="auth-card">
    <div class="auth-header">
        <h1 class="auth-title"><i class="fa-solid fa-hospital-user text-primary"></i> ClinicManager</h1>
        <p class="auth-subtitle">Espace d'authentification et de gestion</p>
    </div>

    <% String error = (String) request.getAttribute("error");
       if (error == null) error = request.getParameter("error");
       if (error != null) { %>
        <div class="alert alert-danger">
            <i class="fa-solid fa-triangle-exclamation"></i> <%= error %>
        </div>
    <% } %>

    <% String msg = request.getParameter("msg");
       if (msg != null) { %>
        <div class="alert alert-success">
            <i class="fa-solid fa-circle-check"></i> <%= msg %>
        </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/auth/login" method="post">
        <div class="form-group">
            <label class="form-label" for="email">Adresse Email</label>
            <input type="email" id="email" name="email" class="form-control" placeholder="nom@exemple.com" required autocomplete="email">
        </div>

        <div class="form-group">
            <label class="form-label" for="password">Mot de passe</label>
            <input type="password" id="password" name="password" class="form-control" placeholder="••••••••" required>
        </div>

        <button type="submit" class="btn btn-primary" style="width: 100%; padding: 0.8rem; font-size: 1rem; margin-top: 1rem;">
            <i class="fa-solid fa-right-to-bracket"></i> Se Connecter
        </button>
    </form>

    <div style="margin-top: 1.5rem; text-align: center; font-size: 0.9rem; color: var(--text-muted);">
        Vous êtes un patient ? <a href="${pageContext.request.contextPath}/auth/register" style="color: var(--primary); font-weight: 700; text-decoration: none;">Créer un compte</a>
    </div>

    <div style="margin-top: 2rem; padding-top: 1rem; border-top: 1px solid var(--border); font-size: 0.8rem; color: var(--text-muted);">
        <p><strong>Comptes de démonstration :</strong></p>
        <ul style="list-style: none; margin-top: 0.5rem; padding-left: 0;">
            <li><strong>Admin :</strong> admin@clinic.com / admin123</li>
            <li><strong>Médecin :</strong> dr.dupont@clinic.com / doctor123</li>
            <li><strong>Patient :</strong> alice@patient.com / patient123</li>
            <li><strong>Staff :</strong> staff@clinic.com / staff123</li>
        </ul>
    </div>
</div>

</body>
</html>
