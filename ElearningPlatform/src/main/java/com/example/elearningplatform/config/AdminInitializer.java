package com.example.elearningplatform.config;

import com.example.elearningplatform.model.User;
import com.example.elearningplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates a predetermined admin user on application startup
 * This ensures there's always at least one admin account
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Check if admin already exists
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@elearning.com");
            admin.setPassword(passwordEncoder.encode("admin123")); // Change this password!
            admin.setRole("ADMIN");

            userRepository.save(admin);

            System.out.println("===========================================");
            System.out.println("DEFAULT ADMIN ACCOUNT CREATED:");
            System.out.println("Username: admin");
            System.out.println("Password: admin123");
            System.out.println("PLEASE CHANGE THIS PASSWORD IMMEDIATELY!");
            System.out.println("===========================================");
        }
    }
}