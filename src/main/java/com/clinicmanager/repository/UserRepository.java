package com.clinicmanager.repository;

import com.clinicmanager.model.User;

import java.util.List;
import java.util.Optional;

public class UserRepository extends GenericRepository<User> {

    public Optional<User> findByEmail(String email) {
        return findSingleResult(
            "SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)",
            "email", email.trim()
        );
    }

    @Override
    public List<User> findAll() {
        return findByQuery("SELECT u FROM User u ORDER BY u.id DESC");
    }
}
