package com.example.oopp.config;

import com.example.oopp.model.User;
import com.example.oopp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initUsers(UserRepository userRepo, BCryptPasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() == 0) {
                userRepo.save(new User(null, "admin", encoder.encode("admin123"), "ADMIN"));
                userRepo.save(new User(null, "ivan", encoder.encode("1234"), "STUDENT"));
                System.out.println("Користувачі створені з шифруванням BCrypt");

            }
        };

    }
}