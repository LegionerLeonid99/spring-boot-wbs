package org.example.team6wbs;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@WithMockUser(username = "testuser", roles = {"STAFF"})
class Team6WbsApplicationTests {

    @Test
    void contextLoads() {
    }

}
