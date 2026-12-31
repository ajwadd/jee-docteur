package com.clinicmanager.util;

import com.clinicmanager.model.*;
import com.clinicmanager.repository.*;

import jakarta.persistence.EntityManager;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Initialise les données de démonstration au premier démarrage.
 * 
 * Utilise JPAUtil.openEntityManager() / closeEntityManager() pour gérer
 * le cycle de vie de l'EM lors de l'initialisation (en dehors du cycle Servlet).
 * 
 * IMPORTANT : On utilise persist() au lieu de save()/merge() ici car persist()
 * rend l'objet original managé directement (pas de copie), ce qui permet aux
 * relations @ManyToOne de fonctionner sans "transient instance" errors.
 */
public class DataInitializer {

    public static void initializeData() {
        // Ouvrir un EntityManager dédié pour l'initialisation
        // (hors contexte HTTP, le filtre ne s'applique pas)
        JPAUtil.openEntityManager();

        try {
            UserRepository userRepository = new UserRepository();
            EntityManager em = JPAUtil.getEntityManager();

            // Vérification idempotente : si l'admin existe déjà, tout est initialisé
            if (userRepository.findByEmail("admin@clinic.com").isPresent()) {
                System.out.println("[INIT] Données déjà initialisées (admin@clinic.com trouvé). Skip.");
                return;
            }

            System.out.println("=== Initialisation des données de test ClinicManager ===");

            JPAUtil.beginTransaction();

            // 1. Admin & Staff
            User adminUser = new User("admin@clinic.com", PasswordUtil.hashPassword("admin123"), Role.ADMIN);
            em.persist(adminUser);

            User staffUser = new User("staff@clinic.com", PasswordUtil.hashPassword("staff123"), Role.STAFF);
            em.persist(staffUser);

            // 2. Departments
            Department deptMedecine = new Department("Médecine", "Service de médecine générale et spécialités médicales");
            em.persist(deptMedecine);

            Department deptChirurgie = new Department("Chirurgie", "Service d'opérations et chirurgie spécialisée");
            em.persist(deptChirurgie);

            Department deptPediatrie = new Department("Pédiatrie", "Service dédié à la santé des enfants et nourrissons");
            em.persist(deptPediatrie);

            Department deptUrgences = new Department("Urgences", "Prise en charge d'urgence 24h/24");
            em.persist(deptUrgences);

            // 3. Specialties
            Specialty specCardio = new Specialty("Cardiologie", "Soins du cœur et du système cardiovasculaire", deptMedecine);
            em.persist(specCardio);

            Specialty specDermato = new Specialty("Dermatologie", "Affections de la peau, cheveux et ongles", deptMedecine);
            em.persist(specDermato);

            Specialty specNeuro = new Specialty("Neurologie", "Affections du système nerveux", deptMedecine);
            em.persist(specNeuro);

            Specialty specPediatrie = new Specialty("Pédiatrie Générale", "Suivi et pédiatrie", deptPediatrie);
            em.persist(specPediatrie);

            Specialty specChirurgie = new Specialty("Chirurgie Générale", "Chirurgie viscérale et générale", deptChirurgie);
            em.persist(specChirurgie);

            // 4. Doctors
            User uDoc1 = new User("dr.dupont@clinic.com", PasswordUtil.hashPassword("doctor123"), Role.DOCTOR);
            em.persist(uDoc1);
            Doctor doc1 = new Doctor(uDoc1, "DOC-001", "Martin", "Dupont", "Dr.", "0612345678", specCardio, deptMedecine);
            em.persist(doc1);

            User uDoc2 = new User("dr.benali@clinic.com", PasswordUtil.hashPassword("doctor123"), Role.DOCTOR);
            em.persist(uDoc2);
            Doctor doc2 = new Doctor(uDoc2, "DOC-002", "Sarah", "Benali", "Dr.", "0698765432", specDermato, deptMedecine);
            em.persist(doc2);

            User uDoc3 = new User("dr.leroy@clinic.com", PasswordUtil.hashPassword("doctor123"), Role.DOCTOR);
            em.persist(uDoc3);
            Doctor doc3 = new Doctor(uDoc3, "DOC-003", "Jean", "Leroy", "Prof.", "0655443322", specPediatrie, deptPediatrie);
            em.persist(doc3);

            // 5. Doctor Availabilities (Monday to Saturday, 08:30 - 17:30)
            DayOfWeek[] workDays = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY};
            for (Doctor doc : new Doctor[]{doc1, doc2, doc3}) {
                for (DayOfWeek day : workDays) {
                    Availability av = new Availability(doc, day, LocalTime.of(8, 30), LocalTime.of(17, 30), AvailabilityStatus.AVAILABLE, LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(6));
                    em.persist(av);
                }
            }

            // 6. Patients
            User uPat1 = new User("alice@patient.com", PasswordUtil.hashPassword("patient123"), Role.PATIENT);
            em.persist(uPat1);
            Patient pat1 = new Patient(uPat1, "AB123456", "Alice", "Martin", LocalDate.of(1992, 5, 14), Gender.FEMALE, "12 Rue de la Paix, Paris", "0611223344", BloodGroup.A_POSITIVE);
            em.persist(pat1);

            User uPat2 = new User("bob@patient.com", PasswordUtil.hashPassword("patient123"), Role.PATIENT);
            em.persist(uPat2);
            Patient pat2 = new Patient(uPat2, "CD789012", "Bob", "Durand", LocalDate.of(1985, 11, 23), Gender.MALE, "45 Avenue Victor Hugo, Lyon", "0677889900", BloodGroup.O_POSITIVE);
            em.persist(pat2);

            // 7. Appointments & Medical Notes
            LocalDate yesterday = LocalDate.now().minusDays(1);
            LocalDate tomorrow = LocalDate.now().plusDays(2);

            // Past Done appointment with Medical Note
            Appointment appPast = new Appointment(pat1, doc1, specCardio, yesterday, LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentType.CONSULTATION, AppointmentStatus.DONE, "Bilan cardiologique annuel");
            em.persist(appPast);

            MedicalNote note = new MedicalNote(doc1, appPast, "Tension artérielle normale (12/8). ECG sans anomalie.", "Le patient se porte très bien. Recommandation d'exercice physique modéré. Prochain contrôle dans 1 an.");
            note.setLocked(true);
            em.persist(note);

            // Future Planned appointment
            Appointment appFuture = new Appointment(pat2, doc2, specDermato, tomorrow, LocalTime.of(14, 0), LocalTime.of(14, 30), AppointmentType.CONSULTATION, AppointmentStatus.PLANNED, "Consultation contrôle grain de beauté");
            em.persist(appFuture);

            JPAUtil.commit();

            System.out.println("=== Initialisation terminée avec succès ===");
        } catch (Exception e) {
            JPAUtil.rollback();
            System.err.println("Erreur lors de l'initialisation: " + e.getMessage());
            e.printStackTrace();
        } finally {
            JPAUtil.closeEntityManager();
        }
    }
}
