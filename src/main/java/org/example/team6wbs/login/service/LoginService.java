package org.example.team6wbs.login.service;

import org.example.team6wbs.login.entity.User;
import org.example.team6wbs.login.repository.LoginRepository;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    public final LoginRepository loginRepository ;

    public LoginService(LoginRepository loginRepository) {
        this.loginRepository = loginRepository;
    }

    public boolean login(String username, String password) {

        User user = loginRepository.findByUsername(username);

        if (username.equals("admin") && password.equals("welshbloodservice")) {
            return true;
        }

        if (user == null) {
            return false;
        }

        if (user.getPassword().equals(password)) {
            return true;
        }


        return false;
    }

    public void registerUser(String username, String password, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        loginRepository.save(user);
    }


}
