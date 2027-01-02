<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inscription Patient - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="auth-wrapper">

<div class="auth-card" style="max-width: 540px;">
    <div class="auth-header">
        <h1 class="auth-title"><i class="fa-solid fa-user-plus text-primary"></i> Inscription Patient</h1>
        <p class="auth-subtitle">Créez votre compte pour prendre rendez-vous en ligne</p>
    </div>

    <% String error = (String) request.getAttribute("error");
       if (error != null) { %>
        <div class="alert alert-danger">
            <i class="fa-solid fa-triangle-exclamation"></i> <%= error %>
        </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/auth/register" method="post">
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
            <div class="form-group">
                <label class="form-label" for="firstName">Prénom</label>
                <input type="text" id="firstName" name="firstName" class="form-control" required placeholder="Ex: Jean">
            </div>

            <div class="form-group">
                <label class="form-label" for="lastName">Nom</label>
                <input type="text" id="lastName" name="lastName" class="form-control" required placeholder="Ex: Dupont">
            </div>
        </div>

        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
            <div class="form-group">
                <label class="form-label" for="cin">CIN</label>
                <input type="text" id="cin" name="cin" class="form-control" placeholder="Ex: AB123456">
            </div>

            <div class="form-group">
                <label class="form-label" for="phone">Téléphone</label>
                <input type="text" id="phone" name="phone" class="form-control" placeholder="Ex: 0612345678">
            </div>
        </div>

        <div class="form-group">
            <label class="form-label" for="email">Adresse Email</label>
            <input type="email" id="email" name="email" class="form-control" required placeholder="nom@exemple.com">
        </div>

        <div class="form-group">
            <label class="form-label" for="password">Mot de passe (≥ 6 caractères)</label>
            <input type="password" id="password" name="password" class="form-control" minlength="6" required placeholder="••••••••">
        </div>

        <button type="submit" class="btn btn-primary" style="width: 100%; padding: 0.8rem; font-size: 1rem; margin-top: 1rem;">
            <i class="fa-solid fa-user-check"></i> Créer Mon Compte
        </button>
    </form>

    <div style="margin-top: 1.5rem; text-align: center; font-size: 0.9rem; color: var(--text-muted);">
        Vous avez déjà un compte ? <a href="${pageContext.request.contextPath}/auth/login" style="color: var(--primary); font-weight: 700; text-decoration: none;">Se connecter</a>
    </div>
</div>

</body>
</html>
