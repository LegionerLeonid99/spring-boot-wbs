package org.example.team6wbs.login.service;

import org.example.team6wbs.hospitals.repository.HospitalRepository;
import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@WithMockUser(username = "testuser", roles = {"ADMIN"})
public class LoginServiceTests {

    @MockitoBean
    private LoginRepository loginRepository;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    // Added mock to prevent context failure since LoginService depends on it
    @MockitoBean
    private HospitalRepository hospitalRepository;

    @Autowired
    private LoginService loginService;

    @Test
    void UserIsAnAdmin() {
        User user = new User();
        user.setUsername("Jack");
        user.setPassword("password");
        user.setRole(Role.ADMIN);

        when(loginRepository.findByUsername("Jack")).thenReturn(user);

        assertTrue(loginService.isAdmin("Jack"));
    }

    @Test
    void UserIsNotAnAdmin() {
        User user = new User();
        user.setUsername("Jack");
        user.setPassword("password");
        user.setRole(Role.SENIOR_STAFF);

        when(loginRepository.findByUsername("Jack")).thenReturn(user);

        assertFalse(loginService.isAdmin("Jack"));
    }

    @Test
    void SuccessfulLogin() {
        User user = new User();
        user.setUsername("Dannil");
        user.setPassword("encodedFlake"); // Assume password is stored encoded
        user.setRole(Role.ADMIN);

        given(loginRepository.findByUsername("Dannil")).willReturn(user);
        given(passwordEncoder.matches("Flake", "encodedFlake")).willReturn(true);

        assertTrue(loginService.login("Dannil", "Flake"));
    }

    @Test
    void WrongPassword() {
        User user = new User();
        user.setUsername("Brian");
        user.setPassword("encodedFlake");
        user.setRole(Role.ADMIN);

        given(loginRepository.findByUsername("Brian")).willReturn(user);
        given(passwordEncoder.matches("Thomp35", "encodedFlake")).willReturn(false);

        assertFalse(loginService.login("Brian", "Thomp35"));
    }

    @Test
    void RegisterDuplicateUser_ThrowsException() {
        String username = "ExistingUser";
        User existingUser = new User();
        existingUser.setUsername(username);

        // Simulate usage existing in database
        when(loginRepository.findByUsername(username)).thenReturn(existingUser);

        // Expect exception
        assertThrows(IllegalStateException.class, () -> {
            loginService.registerUser(username, "pass", "ADMIN", null);
        });

        // Ensure we never tried to save a duplicate
        verify(loginRepository, never()).save(any(User.class));
    }
}
