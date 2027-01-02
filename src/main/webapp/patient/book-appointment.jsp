<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.DoctorDTO,com.clinicmanager.dto.SpecialtyDTO,com.clinicmanager.model.AppointmentType,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Prendre Rendez-vous - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-calendar-plus text-primary"></i> Réserver une Consultation</h1>
            <p class="page-subtitle">Choisissez votre médecin, la date et le créneau horaire souhaité</p>
        </div>
    </div>

    <% String error = (String) request.getAttribute("error");
       if (error != null) { %>
        <div class="alert alert-danger"><i class="fa-solid fa-triangle-exclamation"></i> <%= error %></div>
    <% } %>

    <div class="card" style="max-width: 800px; margin: 0 auto;">
        <form action="${pageContext.request.contextPath}/patient/book-appointment" method="post" id="bookingForm">
            
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1.5rem;">
                <div class="form-group">
                    <label class="form-label" for="specialtySelect">1. Spécialité médicale</label>
                    <select id="specialtySelect" name="specialtyId" class="form-control" onchange="filterDoctors()">
                        <option value="">Toutes les spécialités</option>
                        <% List<SpecialtyDTO> specialties = (List<SpecialtyDTO>) request.getAttribute("specialties");
                           if (specialties != null) {
                               for (SpecialtyDTO s : specialties) { %>
                                <option value="<%= s.getId() %>"><%= s.getName() %> (<%= s.getDepartmentName() %>)</option>
                        <%     }
                           } %>
                    </select>
                </div>

                <div class="form-group">
                    <label class="form-label" for="doctorSelect">2. Choisir un Médecin</label>
                    <select id="doctorSelect" name="doctorId" class="form-control" required onchange="loadSlots()">
                        <option value="">Sélectionner un médecin</option>
                        <% List<DoctorDTO> doctors = (List<DoctorDTO>) request.getAttribute("doctors");
                           if (doctors != null) {
                               for (DoctorDTO d : doctors) { %>
                                <option value="<%= d.getId() %>" data-specialty="<%= d.getSpecialtyId() %>">
                                    <%= d.getFullName() %> - <%= d.getSpecialtyName() %>
                                </option>
                        <%     }
                           } %>
                    </select>
                </div>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1.5rem;">
                <div class="form-group">
                    <label class="form-label" for="dateInput">3. Date du rendez-vous</label>
                    <input type="date" id="dateInput" name="date" class="form-control" required onchange="loadSlots()">
                </div>

                <div class="form-group">
                    <label class="form-label" for="typeSelect">4. Type de rendez-vous</label>
                    <select id="typeSelect" name="type" class="form-control" required>
                        <% for (AppointmentType type : AppointmentType.values()) { %>
                            <option value="<%= type.name() %>"><%= type.getLabel() %></option>
                        <% } %>
                    </select>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label">5. Créneaux Horaires Disponibles</label>
                <div id="slotsContainer" style="min-height: 80px; padding: 1rem; border: 1px dashed var(--border); border-radius: 8px; background: var(--bg-main);">
                    <p style="color: var(--text-muted); text-align: center;">Veuillez sélectionner un médecin et une date.</p>
                </div>
                <input type="hidden" id="slotTime" name="slotTime" required>
            </div>

            <div class="form-group">
                <label class="form-label" for="reason">Motif de consultation (optionnel)</label>
                <textarea id="reason" name="reason" class="form-control" placeholder="Décrivez brièvement le motif de votre visite..."></textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%; padding: 0.8rem; font-size: 1rem;">
                <i class="fa-solid fa-check"></i> Confirmer le Rendez-vous
            </button>
        </form>
    </div>
</div>

<script>
    // Set min date to today
    document.getElementById('dateInput').min = new Date().toISOString().split('T')[0];

    function filterDoctors() {
        const specId = document.getElementById('specialtySelect').value;
        const doctorSelect = document.getElementById('doctorSelect');
        const options = doctorSelect.options;

        for (let i = 0; i < options.length; i++) {
            const opt = options[i];
            if (!opt.value) continue;
            const docSpec = opt.getAttribute('data-specialty');
            if (!specId || docSpec === specId) {
                opt.style.display = '';
            } else {
                opt.style.display = 'none';
            }
        }
        doctorSelect.value = '';
        document.getElementById('slotsContainer').innerHTML = '<p style="color: var(--text-muted); text-align: center;">Veuillez sélectionner un médecin et une date.</p>';
    }

    function loadSlots() {
        const doctorId = document.getElementById('doctorSelect').value;
        const date = document.getElementById('dateInput').value;
        const container = document.getElementById('slotsContainer');
        const slotInput = document.getElementById('slotTime');
        slotInput.value = '';

        if (!doctorId || !date) {
            container.innerHTML = '<p style="color: var(--text-muted); text-align: center;">Veuillez sélectionner un médecin et une date.</p>';
            return;
        }

        container.innerHTML = '<p style="color: var(--primary); text-align: center;"><i class="fa-solid fa-spinner fa-spin"></i> Chargement des créneaux disponibles...</p>';

        fetch('${pageContext.request.contextPath}/api/slots?doctorId=' + doctorId + '&date=' + date)
            .then(res => res.json())
            .then(slots => {
                if (!slots || slots.length === 0) {
                    container.innerHTML = '<p style="color: var(--danger); text-align: center;"><i class="fa-solid fa-circle-exclamation"></i> Aucun créneau disponible à cette date (Médecin indisponible, jour fermé ou créneaux complets).</p>';
                    return;
                }

                let html = '<div class="slots-grid">';
                slots.forEach(slot => {
                    const timeStr = slot.startTime + ' - ' + slot.endTime;
                    if (slot.available) {
                        html += `<button type="button" class="slot-btn" onclick="selectSlot(this, '\${slot.startTime}')">\${slot.startTime}</button>`;
                    } else {
                        html += `<button type="button" class="slot-btn disabled" title="\${slot.reason || 'Indisponible'}" disabled>\${slot.startTime}</button>`;
                    }
                });
                html += '</div>';
                container.innerHTML = html;
            })
            .catch(err => {
                container.innerHTML = '<p style="color: var(--danger); text-align: center;">Erreur de chargement des créneaux.</p>';
            });
    }

    function selectSlot(btn, startTime) {
        document.querySelectorAll('.slot-btn').forEach(b => b.classList.remove('selected'));
        btn.classList.add('selected');
        document.getElementById('slotTime').value = startTime;
    }
</script>

<footer>
    <p>&copy; 2026 ClinicManager - Prise de rendez-vous sécurisée</p>
</footer>

</body>
</html>
