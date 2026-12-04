package com.example.demo.auth.service;

import com.example.demo.auth.util.PasswordUtils;
import com.example.demo.team.entity.User;
import com.example.demo.team.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final SessionAuth sessionAuth;

    public AuthService(UserRepository userRepository, SessionAuth sessionAuth) {
        this.userRepository = userRepository;
        this.sessionAuth = sessionAuth;
    }

    @Transactional(readOnly = true)
    public User authenticate(String email, String password) {
        if (email == null || email.isBlank() || password == null) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(email.trim())
                .filter(User::isActive)
                .filter(user -> PasswordUtils.matches(password, user.getPasswordHash()))
                .orElse(null);
    }

    public void signIn(User user) {
        sessionAuth.signIn(user.getId(), user.getRole().getKey());
    }

    public void signOut() {
        sessionAuth.signOut();
    }

    public boolean isAuthenticated() {
        return sessionAuth.isAuthenticated();
    }

    public boolean isAdmin() {
        return sessionAuth.isAdmin();
    }
}
