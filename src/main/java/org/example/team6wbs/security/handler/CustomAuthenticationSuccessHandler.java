package org.example.team6wbs.security.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.team6wbs.login.entity.Role;
import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final LoginRepository loginRepository;

    public CustomAuthenticationSuccessHandler(LoginRepository loginRepository) {
        this.loginRepository = loginRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        String username = authentication.getName();
        User user = loginRepository.findByUsername(username);

        String targetUrl = "/";

        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("loggedInUser", user);
            Role role = user.getRole() != null ? user.getRole() : Role.STAFF;
            session.setAttribute("userRole", role.name());

            if (role == Role.ADMIN) {
                targetUrl = "/adminDashboard";
            } else if (role == Role.SENIOR_STAFF) {
                targetUrl = "/seniorStaffDashboard";
            } else {
                targetUrl = "/staffDashboard";
            }
        }

        response.sendRedirect(targetUrl);
    }
}
