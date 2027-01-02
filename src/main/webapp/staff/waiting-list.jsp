<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.clinicmanager.dto.WaitingListDTO,com.clinicmanager.dto.DoctorDTO,com.clinicmanager.model.Patient,java.util.List" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Liste d'Attente - ClinicManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        .slots-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
            gap: 0.5rem;
            margin-top: 0.8rem;
        }
        .slot-btn {
            padding: 0.5rem;
            border: 2px solid var(--primary, #0284c7);
            background: white;
            color: var(--primary, #0284c7);
            border-radius: 6px;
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
        
        /* Modal Overlay */
        .modal-overlay {
            display: none;
            position: fixed;
            top: 0; left: 0; width: 100%; height: 100%;
            background: rgba(0,0,0,0.5);
            z-index: 1000;
            align-items: center;
            justify-content: center;
        }
        .modal-overlay.active {
            display: flex;
        }
        .modal-card {
            background: white;
            border-radius: 12px;
            width: 90%;
            max-width: 600px;
            padding: 1.5rem;
            box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1);
        }
    </style>
</head>
<body>

<jsp:include page="/WEB-INF/includes/navbar.jsp" />

<div class="container">
    <div class="page-header">
        <div>
            <h1 class="page-title"><i class="fa-solid fa-users-rectangle text-primary"></i> Liste d'Attente & Attribution</h1>
            <p class="page-subtitle">Gestion des demandes d'attente et attribution directe de rendez-vous aux patients</p>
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

    <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 2rem;">
        <div class="card">
            <div class="card-title"><i class="fa-solid fa-user-plus text-primary"></i> Inscrire sur Liste d'Attente</div>
            <form action="${pageContext.request.contextPath}/staff/add-waiting-list" method="post">
                <div class="form-group">
                    <label class="form-label">Sélectionner Patient</label>
                    <select name="patientId" class="form-control" required>
                        <option value="">Sélectionner un patient...</option>
                        <% List<Patient> patients = (List<Patient>) request.getAttribute("patients");
                           if (patients != null) {
                               for (Patient p : patients) { %>
                                <option value="<%= p.getId() %>"><%= p.getFullName() %> (<%= p.getPhone() != null ? p.getPhone() : "Sans tél" %>)</option>
                        <%     }
                           } %>
                    </select>
                </div>

                <div class="form-group">
                    <label class="form-label">Date souhaitée</label>
                    <input type="date" name="requestedDate" class="form-control" required>
                </div>

                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-plus"></i> Inscrire en Attente</button>
            </form>
        </div>

        <div class="card">
            <div class="card-title"><i class="fa-solid fa-list-ol text-primary"></i> Patients en Attente</div>
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>N° Ordre</th>
                            <th>Patient</th>
                            <th>Téléphone</th>
                            <th>Date Souhaitée</th>
                            <th>Inscrit le</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% List<WaitingListDTO> list = (List<WaitingListDTO>) request.getAttribute("waitingList");
                           if (list != null && !list.isEmpty()) {
                               for (int i = 0; i < list.size(); i++) {
                                   WaitingListDTO item = list.get(i); %>
                                <tr>
                                    <td><strong>#<%= i + 1 %></strong></td>
                                    <td><strong><%= item.getPatientName() %></strong></td>
                                    <td><%= item.getPatientPhone() != null ? item.getPatientPhone() : "-" %></td>
                                    <td><span class="badge badge-planned"><%= item.getRequestedDate() %></span></td>
                                    <td><%= item.getCreatedAt() %></td>
                                    <td>
                                        <button type="button" class="btn btn-sm btn-success" 
                                                onclick="openAssignModal(<%= item.getId() %>, '<%= item.getPatientName().replace("'", "\\'") %>', '<%= item.getRequestedDate() %>')">
                                            <i class="fa-solid fa-calendar-check"></i> Donner RDV
                                        </button>
                                    </td>
                                </tr>
                        <%     }
                           } else { %>
                            <tr><td colspan="6" style="text-align:center;">Aucun patient en liste d'attente.</td></tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<!-- MODAL ATTRIBUTION RDV -->
<div class="modal-overlay" id="assignModal">
    <div class="modal-card">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem;">
            <h3 style="margin: 0; color: var(--primary);"><i class="fa-solid fa-calendar-check"></i> Attribution de Rendez-vous</h3>
            <button type="button" onclick="closeAssignModal()" style="background: none; border: none; font-size: 1.5rem; cursor: pointer; color: #64748b;">&times;</button>
        </div>
        
        <p style="margin-bottom: 1rem;">Attribuer un rendez-vous ferme au patient <strong id="modalPatientName"></strong></p>

        <form action="${pageContext.request.contextPath}/staff/convert-waiting-list" method="post" id="convertForm">
            <input type="hidden" name="waitingListId" id="modalWaitingListId">
            <input type="hidden" name="startTime" id="modalStartTime" required>

            <div class="form-group">
                <label class="form-label">Choix du Médecin</label>
                <select name="doctorId" id="modalDoctorId" class="form-control" onchange="loadModalSlots()" required>
                    <option value="">Sélectionner un médecin...</option>
                    <% List<DoctorDTO> doctors = (List<DoctorDTO>) request.getAttribute("doctors");
                       if (doctors != null) {
                           for (DoctorDTO doc : doctors) { %>
                            <option value="<%= doc.getId() %>"><%= doc.getTitle() %> <%= doc.getFullName() %> (<%= doc.getSpecialtyName() %>)</option>
                    <%     }
                       } %>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Date du Rendez-vous</label>
                <input type="date" name="date" id="modalDate" class="form-control" onchange="loadModalSlots()" required>
            </div>

            <div class="form-group">
                <label class="form-label">Créneaux Disponibles</label>
                <div id="modalSlotsContainer" style="min-height: 50px; padding: 0.8rem; background: #f8fafc; border: 1px dashed #cbd5e1; border-radius: 8px;">
                    <p style="color: #64748b; text-align: center; margin: 0;">Veuillez sélectionner un médecin et une date.</p>
                </div>
            </div>

            <div style="display: flex; gap: 1rem; justify-content: flex-end; margin-top: 1.5rem;">
                <button type="button" class="btn btn-secondary" onclick="closeAssignModal()">Annuler</button>
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-check"></i> Confirmer et Créer le RDV</button>
            </div>
        </form>
    </div>
</div>

<footer>
    <p>&copy; 2026 ClinicManager - Liste d'Attente</p>
</footer>

<script>
    function openAssignModal(waitingListId, patientName, requestedDate) {
        document.getElementById('modalWaitingListId').value = waitingListId;
        document.getElementById('modalPatientName').innerText = patientName;
        document.getElementById('modalDate').value = requestedDate;
        document.getElementById('modalStartTime').value = '';
        document.getElementById('modalSlotsContainer').innerHTML = '<p style="color: #64748b; text-align: center; margin: 0;">Veuillez choisir un médecin.</p>';
        document.getElementById('assignModal').classList.add('active');
        
        loadModalSlots();
    }

    function closeAssignModal() {
        document.getElementById('assignModal').classList.remove('active');
    }

    function loadModalSlots() {
        const doctorId = document.getElementById('modalDoctorId').value;
        const date = document.getElementById('modalDate').value;
        const container = document.getElementById('modalSlotsContainer');
        const slotInput = document.getElementById('modalStartTime');
        slotInput.value = '';

        if (!doctorId || !date) {
            container.innerHTML = '<p style="color: #64748b; text-align: center; margin: 0;">Veuillez choisir un médecin et une date.</p>';
            return;
        }

        container.innerHTML = '<p style="color: var(--primary); text-align: center; margin: 0;"><i class="fa-solid fa-spinner fa-spin"></i> Recherche des créneaux disponibles...</p>';

        fetch('${pageContext.request.contextPath}/api/slots?doctorId=' + doctorId + '&date=' + date)
            .then(res => res.json())
            .then(slots => {
                if (!slots || slots.length === 0) {
                    container.innerHTML = '<p style="color: #ef4444; text-align: center; margin: 0;"><i class="fa-solid fa-circle-exclamation"></i> Aucun créneau disponible pour ce médecin à cette date.</p>';
                    return;
                }

                let html = '<div class="slots-grid">';
                let availableCount = 0;
                slots.forEach(slot => {
                    if (slot.available) {
                        availableCount++;
                        html += `<button type="button" class="slot-btn" onclick="selectModalSlot(this, '\${slot.startTime}')">\${slot.startTime}</button>`;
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

    function selectModalSlot(btn, startTime) {
        document.querySelectorAll('#modalSlotsContainer .slot-btn').forEach(b => b.classList.remove('selected'));
        btn.classList.add('selected');
        document.getElementById('modalStartTime').value = startTime;
    }

    document.getElementById('convertForm').addEventListener('submit', function(e) {
        const slotTime = document.getElementById('modalStartTime').value;
        if (!slotTime) {
            e.preventDefault();
            alert('Veuillez sélectionner un créneau horaire disponible.');
        }
    });
</script>

</body>
</html>
