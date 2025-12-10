package org.example.team6wbs.login.service;

import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.repository.LoginRepository;
import org.example.team6wbs.hospitals.repository.HospitalRepository;
import org.example.team6wbs.login.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = LoginService.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)

public class LoginServiceTests {

    @MockitoBean
    private LoginRepository loginRepository;

    @MockitoBean
    private HospitalRepository hospitalRepository;

    @Autowired
    private LoginService loginService;

    @Test
    void UserIsAnAdmin()  {

        User user = new User();
        user.setUsername("Jack");
        user.setPassword("password");
        user.setRole(Role.ADMIN);

        when(loginRepository.findByUsername("Jack")).thenReturn(user);

        assertTrue(loginService.isAdmin("Jack"));
    }

    @Test
    void UserIsNotAnAdmin()  {

        User user = new User();
        user.setUsername("Jack");
        user.setPassword("password");
        user.setRole(Role.SENIOR_STAFF);

        when(loginRepository.findByUsername("Jack")).thenReturn(user);

        assertFalse(loginService.isAdmin("Jack"));
    }

    @Test
    void SuccessfulLogin()  {

        User user = new User();
        user.setUsername("Dannil");
        user.setPassword("Flake");
        user.setRole(Role.ADMIN);

        given(loginRepository.findByUsername("Dannil")).willReturn(user);

        assertTrue(loginService.login("Dannil", "Flake"));
    }

    @Test
    void WrongPassword()  {

        User user = new User();
        user.setUsername("Brian");
        user.setPassword("Flake");
        user.setRole(Role.ADMIN);

        given(loginRepository.findByUsername("Brian")).willReturn(user);

        assertFalse(loginService.login("Brian", "Thomp35"));
    }

}
