package org.example.team6wbs.login.config;

import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminDataInitializer {

    @Bean
    public CommandLineRunner initAdminUser(LoginRepository loginRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            String adminUsername = "admin";

            // Check if admin already exists to avoid duplicates or errors
            if (loginRepository.findByUsername(adminUsername) == null) {
                User admin = new User();
                admin.setUsername(adminUsername);
                // Encrypt the password using the same BCrypt bean as SecurityConfig
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setHospital(null); // Admin doesn't necessarily belong to a specific hospital

                loginRepository.save(admin);
            }
        };
    }
}
