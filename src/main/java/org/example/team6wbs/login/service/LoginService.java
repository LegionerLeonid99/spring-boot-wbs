package org.example.team6wbs.login.service;

import org.example.team6wbs.hospitals.repository.HospitalRepository;
import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    public final LoginRepository loginRepository;
    private final HospitalRepository hospitalRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginService(LoginRepository loginRepository, HospitalRepository hospitalRepository, PasswordEncoder passwordEncoder) {
        this.loginRepository = loginRepository;
        this.hospitalRepository = hospitalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        String rawPassword = password.trim();
        String cleanUsername = username.trim();

        User user = loginRepository.findByUsername(cleanUsername);

        if (user == null) {
            return false;
        }

        String storedPasswordHash = user.getPassword();
        if (storedPasswordHash == null || storedPasswordHash.isEmpty()) {
            return false;
        }

        return passwordEncoder.matches(rawPassword, storedPasswordHash);
    }


    public void registerUser(String username, String password, String role, Long hospitalId) {

        if (loginRepository.findByUsername(username) != null) {
            throw new IllegalStateException("Username already exists");
        }

        User user = new User();
        user.setUsername(username);
        // Ensure we encode the password here
        user.setPassword(passwordEncoder.encode(password));

        // Safely parse role; default to STAFF if invalid or null
        if (role != null) {
            try {
                user.setRole(Role.valueOf(role.toUpperCase()));
            } catch (IllegalArgumentException e) {
                user.setRole(Role.STAFF);
            }
        } else {
            user.setRole(Role.STAFF);
        }

        // Assign hospital if provided
        if (hospitalId != null) {
            hospitalRepository.findById(hospitalId).ifPresent(user::setHospital);
        }

        loginRepository.save(user);
    }

    // Check if the user has ADMIN role
    public boolean isAdmin(String username) {
        if (username == null) return false;
        User user = loginRepository.findByUsername(username);
        return user != null && user.getRole() == Role.ADMIN;
    }
}
