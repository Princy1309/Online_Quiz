package com.example.onlinequiz.config;

import com.example.onlinequiz.entity.Role;
import com.example.onlinequiz.entity.User;
import com.example.onlinequiz.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner init(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByEmail("admin@quiz.com").isEmpty()) {
                User admin = new User();
                admin.setEmail("admin@quiz.com");
                admin.setName("Admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRoles(Set.of(Role.ROLE_ADMIN));
                admin.setEnabled(true);
                userRepository.save(admin);
                System.out.println("Created default admin: admin@quiz.com / admin123");
            }
        };
    }
}
