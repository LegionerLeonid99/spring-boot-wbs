package org.example.team6wbs.login.service;

import org.example.team6wbs.hospitals.repository.HospitalRepository;
import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    public final LoginRepository loginRepository;
    private final HospitalRepository hospitalRepository;

    public LoginService(LoginRepository loginRepository, HospitalRepository hospitalRepository) {
        this.loginRepository = loginRepository;
        this.hospitalRepository = hospitalRepository;
    }

    public boolean login(String username, String password) {
        if (username == null || password == null) {
            System.out.println("Null username or password");
            return false;
        }

        User user = loginRepository.findByUsername(username);

        if (user == null) {
            return false;
        }

        return password.equals(user.getPassword());
    }


    public boolean isAdmin(String username) {
        if (username == null) return false;
        User user = loginRepository.findByUsername(username);
        return user != null && user.getRole() == Role.ADMIN;
    }

    public void registerUser(String username, String password, String role, Long hospitalId) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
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


}
