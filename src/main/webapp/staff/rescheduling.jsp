<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.AppointmentDTO,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Replanification - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        .slots-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(110px, 1fr));
            gap: 0.6rem;
            margin-top: 0.8rem;
        }
        .slot-btn {
            padding: 0.6rem 0.8rem;
            border: 2px solid var(--primary, #0284c7);
            background: white;
            color: var(--primary, #0284c7);
            border-radius: 8px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.2s ease;
            text-align: center;
        }
        .slot-btn:hover:not(.disabled) {
            background: var(--primary, #0284c7);
            color: white;
        }
        .slot-btn.selected {
            background: var(--primary, #0284c7);
            color: white;
            box-shadow: 0 0 0 3px rgba(2, 132, 199, 0.3);
        }
        .slot-btn.disabled {
            border-color: #cbd5e1;
            background: #f1f5f9;
            color: #94a3b8;
            cursor: not-allowed;
            opacity: 0.6;
        }
    </style>
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-clock-rotate-left text-primary"></i> Replanification de Rendez-vous</h1>
            <p class="page-subtitle">Modifiez les dates ou horaires des rendez-vous des patients</p>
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
        <div class="card-title"><i class="fa-solid fa-calendar-pen text-primary"></i> Formulaire de Replanification</div>
        <form action="${pageContext.request.contextPath}/staff/rescheduling" method="post" id="rescheduleForm">
            <div class="form-group">
                <label class="form-label">Sélectionner le Rendez-vous à Replanifier</label>
                <select name="appointmentId" id="appointmentSelect" class="form-control" onchange="onAppointmentChange()" required>
                    <option value="">Sélectionner un rendez-vous...</option>
                    <% List<AppointmentDTO> apps = (List<AppointmentDTO>) request.getAttribute("appointments");
                       if (apps != null) {
                           for (AppointmentDTO app : apps) { %>
                            <option value="<%= app.getId() %>" data-doctor-id="<%= app.getDoctorId() %>" data-doctor-name="<%= app.getDoctorName() %>">
                                #<%= app.getId() %> - <%= app.getPatientName() %> avec <%= app.getDoctorName() %> (Actuel: <%= app.getAppointmentDate() %> à <%= app.getStartTime() %>)
                            </option>
                    <%     }
                       } %>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Nouvelle Date</label>
                <input type="date" name="newDate" id="dateInput" class="form-control" onchange="loadSlots()" required>
            </div>

            <div class="form-group">
                <label class="form-label">Créneaux Horaires Disponibles pour le Médecin</label>
                <input type="hidden" name="startTime" id="slotTime" required>
                <div id="slotsContainer" style="min-height: 60px; padding: 1rem; background: #f8fafc; border: 1px dashed #cbd5e1; border-radius: 8px;">
                    <p style="color: #64748b; text-align: center; margin: 0;">Veuillez choisir un rendez-vous et une nouvelle date pour voir les créneaux disponibles.</p>
                </div>
            </div>

            <button type="submit" class="btn btn-primary" style="margin-top: 1rem;"><i class="fa-solid fa-arrows-rotate"></i> Replanifier le Rendez-vous</button>
        </form>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Replanification</p>
</footer>

<script>
    function onAppointmentChange() {
        loadSlots();
    }

    function loadSlots() {
        const appointmentSelect = document.getElementById('appointmentSelect');
        const selectedOption = appointmentSelect.options[appointmentSelect.selectedIndex];
        const doctorId = selectedOption ? selectedOption.getAttribute('data-doctor-id') : null;
        const date = document.getElementById('dateInput').value;
        const container = document.getElementById('slotsContainer');
        const slotInput = document.getElementById('slotTime');
        slotInput.value = '';

        if (!doctorId || !date) {
            container.innerHTML = '<p style="color: #64748b; text-align: center; margin: 0;">Veuillez choisir un rendez-vous et une nouvelle date pour voir les créneaux disponibles.</p>';
            return;
        }

        container.innerHTML = '<p style="color: var(--primary); text-align: center; margin: 0;"><i class="fa-solid fa-spinner fa-spin"></i> Recherche des créneaux disponibles respectant les congés et pauses...</p>';

        fetch('${pageContext.request.contextPath}/api/slots?doctorId=' + doctorId + '&date=' + date)
            .then(res => res.json())
            .then(slots => {
                if (!slots || slots.length === 0) {
                    container.innerHTML = '<p style="color: #ef4444; text-align: center; margin: 0;"><i class="fa-solid fa-circle-exclamation"></i> Aucun créneau disponible à cette date (Médecin absent/en congé, jour fermé ou planning complet).</p>';
                    return;
                }

                let html = '<div class="slots-grid">';
                let availableCount = 0;
                slots.forEach(slot => {
                    if (slot.available) {
                        availableCount++;
                        html += `<button type="button" class="slot-btn" onclick="selectSlot(this, '\${slot.startTime}')">\${slot.startTime}</button>`;
                    } else {
                        html += `<button type="button" class="slot-btn disabled" title="\${slot.reason || 'Indisponible'}" disabled>\${slot.startTime}</button>`;
                    }
                });
                html += '</div>';

                if (availableCount === 0) {
                    container.innerHTML = '<p style="color: #ef4444; text-align: center; margin: 0;"><i class="fa-solid fa-circle-exclamation"></i> Aucun créneau libre pour ce médecin à cette date.</p>';
                } else {
                    container.innerHTML = html;
                }
            })
            .catch(err => {
                container.innerHTML = '<p style="color: #ef4444; text-align: center; margin: 0;">Erreur lors de la récupération des créneaux.</p>';
            });
    }

    function selectSlot(btn, startTime) {
        document.querySelectorAll('.slot-btn').forEach(b => b.classList.remove('selected'));
        btn.classList.add('selected');
        document.getElementById('slotTime').value = startTime;
    }

    document.getElementById('rescheduleForm').addEventListener('submit', function(e) {
        const slotTime = document.getElementById('slotTime').value;
        if (!slotTime) {
            e.preventDefault();
            alert('Veuillez sélectionner un créneau horaire disponible parmi les propositions.');
        }
    });
</script>

</body>
</html>
