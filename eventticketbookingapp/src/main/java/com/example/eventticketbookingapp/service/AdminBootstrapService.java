package com.example.eventticketbookingapp.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.eventticketbookingapp.model.User;
import com.example.eventticketbookingapp.repository.UserRepository;

@Component
public class AdminBootstrapService implements ApplicationRunner {

    private static final String ADMIN_EMAIL = "admin@eventticketbookingapp.com";
    private static final String ADMIN_PASSWORD = "Admin@1234";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrapService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        userRepository.findByEmail(ADMIN_EMAIL).ifPresentOrElse(existingUser -> {
            if (!"ADMIN".equalsIgnoreCase(existingUser.getRole())) {
                existingUser.setRole("ADMIN");
                userRepository.save(existingUser);
            }
        }, () -> {
            User admin = new User();
            admin.setFirstName("System");
            admin.setLastName("Admin");
            admin.setEmail(ADMIN_EMAIL);
            admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
            admin.setRole("ADMIN");
            admin.setEnabled(true);
            userRepository.save(admin);
        });
    }
}
