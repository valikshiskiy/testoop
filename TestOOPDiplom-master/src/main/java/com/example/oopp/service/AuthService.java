package com.example.oopp.service;

import com.example.oopp.model.User;
import com.example.oopp.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private int globalSessionVersion = 0;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .orElse(null);
    }
    public boolean register(String username, String password, String role) {
        if (userRepository.findByUsername(username).isPresent()) return false;

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole(role);
        userRepository.save(newUser);
        return true;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public void toggleBlockUser(Long id) {
        userRepository.findById(id).ifPresent(user -> {
            if (!"ADMIN".equals(user.getRole())) {
                user.setBlocked(!user.isBlocked());
                userRepository.save(user);
            }
        });
    }
    public void resetPassword(Long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setPassword(passwordEncoder.encode("1234"));
            userRepository.save(user);
        });
    }
    public void invalidateAllSessions() {
        List<User> users = userRepository.findAll();
        for (User u : users) {
            u.setSessionVersion(u.getSessionVersion() + 1);
        }
        userRepository.saveAll(users);
    }
    public int getGlobalSessionVersion() {
        return globalSessionVersion;
    }
}