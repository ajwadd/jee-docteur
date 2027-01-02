<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AvailabilityDTO,com.clinicmanager.model.DoctorAbsence,java.time.DayOfWeek,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes Disponibilités - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-clock text-primary"></i> Gestion des Horaires & Absences</h1>
            <p class="page-subtitle">Définissez vos plannings hebdomadaires et déclarez vos congés</p>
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

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 2rem;">
        <div class="card">
            <div class="card-title"><i class="fa-solid fa-calendar-plus text-primary"></i> Ajouter un Créneau Régulier</div>
            <form action="${pageContext.request.contextPath}/doctor/availabilities" method="post">
                <div class="form-group">
                    <label class="form-label" for="dayOfWeek">Jour de la semaine</label>
                    <select id="dayOfWeek" name="dayOfWeek" class="form-control" required>
                        <option value="MONDAY">Lundi</option>
                        <option value="TUESDAY">Mardi</option>
                        <option value="WEDNESDAY">Mercredi</option>
                        <option value="THURSDAY">Jeudi</option>
                        <option value="FRIDAY">Vendredi</option>
                        <option value="SATURDAY">Samedi</option>
                    </select>
                </div>

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <label class="form-label" for="startTime">Heure Début</label>
                        <input type="time" id="startTime" name="startTime" class="form-control" value="08:30" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="endTime">Heure Fin</label>
                        <input type="time" id="endTime" name="endTime" class="form-control" value="12:00" required>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-plus"></i> Ajouter au planning</button>
            </form>
        </div>

        <div class="card">
            <div class="card-title"><i class="fa-solid fa-umbrella-beach text-primary"></i> Déclarer une Absence / Congé</div>
            <form action="${pageContext.request.contextPath}/doctor/add-absence" method="post">
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                    <div class="form-group">
                        <label class="form-label">Date Début</label>
                        <input type="date" name="startDate" class="form-control" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Date Fin</label>
                        <input type="date" name="endDate" class="form-control" required>
                    </div>
                </div>

                <div class="form-group">
                    <label class="form-label">Motif du congé</label>
                    <input type="text" name="reason" class="form-control" placeholder="Congé annuel, formation..." required>
                </div>

                <button type="submit" class="btn btn-outline"><i class="fa-solid fa-calendar-xmark"></i> Enregistrer l'absence</button>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-title"><i class="fa-solid fa-list-check text-primary"></i> Mes Plannings Hebdomadaires</div>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Jour</th>
                        <th>Plage Horaire</th>
                        <th>Statut</th>
                    </tr>
                </thead>
                <tbody>
                    <% List<AvailabilityDTO> avs = (List<AvailabilityDTO>) request.getAttribute("availabilities");
                       if (avs != null && !avs.isEmpty()) {
                           for (AvailabilityDTO av : avs) { %>
                            <tr>
                                <td><strong><%= av.getDayOfWeek() %></strong></td>
                                <td><%= av.getStartTime() %> - <%= av.getEndTime() %></td>
                                <td><span class="badge badge-active"><%= av.getStatus() %></span></td>
                            </tr>
                    <%     }
                       } else { %>
                        <tr><td colspan="3" style="text-align:center;">Aucune disponibilité enregistrée.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Disponibilités et horaires</p>
</footer>

</body>
</html>
