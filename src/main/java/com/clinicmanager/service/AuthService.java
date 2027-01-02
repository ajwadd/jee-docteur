package com.clinicmanager.service;

import com.clinicmanager.dto.UserDTO;
import com.clinicmanager.exception.DuplicateEmailException;
import com.clinicmanager.exception.UserNotFoundException;
import com.clinicmanager.model.Patient;
import com.clinicmanager.model.Role;
import com.clinicmanager.model.User;
import com.clinicmanager.repository.PatientRepository;
import com.clinicmanager.repository.UserRepository;
import com.clinicmanager.util.JPAUtil;
import com.clinicmanager.util.PasswordUtil;

import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;

    public AuthService() {
        this.userRepository = new UserRepository();
        this.patientRepository = new PatientRepository();
    }

    public AuthService(UserRepository userRepository, PatientRepository patientRepository) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
    }

    public User authenticate(String email, String password) {
        if (email == null || password == null) {
            throw new IllegalArgumentException("Email et mot de passe requis.");
        }
        Optional<User> userOpt = userRepository.findByEmail(email.trim());
        if (userOpt.isEmpty()) {
            throw new UserNotFoundException("Identifiants invalides.");
        }
        User user = userOpt.get();
        if (!user.isActive()) {
            throw new IllegalStateException("Ce compte est désactivé. Veuillez contacter l'administration.");
        }
        if (!PasswordUtil.checkPassword(password, user.getPassword())) {
            throw new IllegalArgumentException("Identifiants invalides.");
        }
        return user;
    }

    public User registerPatient(String email, String password, String firstName, String lastName, String phone, String cin) {
        if (email == null || email.trim().isEmpty() || password == null || password.length() < 6) {
            throw new IllegalArgumentException("L'adresse email est requise et le mot de passe doit contenir au moins 6 caractères.");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateEmailException("Cet email est déjà utilisé.");
        }

        try {
            JPAUtil.beginTransaction();

            User user = new User();
            user.setEmail(email.trim());
            user.setPassword(PasswordUtil.hashPassword(password));
            user.setRole(Role.PATIENT);
            user.setActive(true);

            User savedUser = userRepository.save(user);

            Patient patient = new Patient();
            patient.setUser(savedUser);
            patient.setFirstName(firstName);
            patient.setLastName(lastName);
            patient.setPhone(phone);
            patient.setCin(cin);

            patientRepository.save(patient);

            JPAUtil.commit();
            return savedUser;
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit contenir au moins 6 caractères.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé."));

        if (!PasswordUtil.checkPassword(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("L'ancien mot de passe est incorrect.");
        }

        try {
            JPAUtil.beginTransaction();
            user.setPassword(PasswordUtil.hashPassword(newPassword));
            userRepository.save(user);
            JPAUtil.commit();
        } catch (Exception e) {
            JPAUtil.rollback();
            throw e;
        }
    }
}
