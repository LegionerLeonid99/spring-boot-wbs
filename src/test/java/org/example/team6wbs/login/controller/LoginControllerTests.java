package org.example.team6wbs.login.controller;

import org.example.team6wbs.hospitals.repository.HospitalRepository;
import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.repository.LoginRepository;
import org.example.team6wbs.login.service.LoginService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.example.team6wbs.login.entity.User;


@WebMvcTest(LoginController.class)


public class LoginControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoginService loginService;

    @MockitoBean
    private HospitalRepository hospitalRepository;


    @MockitoBean
    private LoginRepository loginRepository;


    @Test
    void ValidLogin() throws Exception {

        when(loginService.login("Rishy", "Wingar")).thenReturn(true);

        mockMvc.perform(post("/login")
                        .param("username", "Rishy")
                        .param("password", "Wingar"))
                .andExpect(status().is3xxRedirection());
    }


    @Test
    void InvalidLogin() throws Exception {

        when(loginService.login("Rishy", "Bananas")).thenReturn(false);

        mockMvc.perform(post("/login")
                        .param("username", "Rishy")
                        .param("password", "Bananas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));
    }


    @Test
    void AdminLoginRedirect() throws Exception {

        User user = new User();
        user.setUsername("Rishy");
        user.setPassword("Wingar");
        user.setRole(Role.ADMIN);

        when(loginService.login("Rishy", "Wingar")).thenReturn(true);
        when(loginRepository.findByUsername("Rishy")).thenReturn(user);
        mockMvc.perform(post("/login")
                        .param("username", "Rishy")
                        .param("password", "Wingar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/adminDashboard"));
    }

@Test
void SeniorStaffLoginRedirect() throws Exception {

    User user = new User();
    user.setUsername("Rishy");
    user.setPassword("Wingar");
    user.setRole(Role.SENIOR_STAFF);

    when(loginService.login("Rishy", "Wingar")).thenReturn(true);
    when(loginRepository.findByUsername("Rishy")).thenReturn(user);
    mockMvc.perform(post("/login")
                    .param("username", "Rishy")
                    .param("password", "Wingar"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/seniorStaffDashboard"));
}

    @Test
    void StaffLoginRedirect() throws Exception {

        User user = new User();
        user.setUsername("Rishy");
        user.setPassword("Wingar");
        user.setRole(Role.STAFF);

        when(loginService.login("Rishy", "Wingar")).thenReturn(true);
        when(loginRepository.findByUsername("Rishy")).thenReturn(user);
        mockMvc.perform(post("/login")
                        .param("username", "Rishy")
                        .param("password", "Wingar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staffDashboard"));
    }


}