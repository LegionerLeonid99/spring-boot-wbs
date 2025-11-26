package org.example.team6wbs.login.repository;

import org.example.team6wbs.login.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;



public interface LoginRepository extends JpaRepository<User, Long> {

    User findByUsername(String username);
}
