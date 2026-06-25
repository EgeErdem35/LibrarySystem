package com.ege.librarysystem.config;

import com.ege.librarysystem.entity.Role;
import com.ege.librarysystem.entity.User;
import com.ege.librarysystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedDefaultAdmin(UserRepository userRepository,
                                              PasswordEncoder passwordEncoder,
                                              @Value("${app.admin.name}") String adminName,
                                              @Value("${app.admin.email}") String adminEmail,
                                              @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = new User();
                admin.setName(adminName);
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRole(Role.ADMIN);
                admin.setEnabled(true);
                userRepository.save(admin);
            }
        };
    }
}
