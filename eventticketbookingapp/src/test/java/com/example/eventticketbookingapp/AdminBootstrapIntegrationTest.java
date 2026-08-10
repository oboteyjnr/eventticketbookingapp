package com.example.eventticketbookingapp;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import com.example.eventticketbookingapp.model.User;
import com.example.eventticketbookingapp.repository.UserRepository;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:eventticketbookingapp-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
class AdminBootstrapIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldCreateDefaultAdminUserOnStartup() {
        Optional<User> admin = userRepository.findByEmail("admin@eventticketbookingapp.com");

        assertTrue(admin.isPresent());
        assertEquals("ADMIN", admin.get().getRole());
    }
}
