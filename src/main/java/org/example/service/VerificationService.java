package org.example.service;

import jakarta.ejb.Asynchronous;
import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Stateless;
import org.example.dao.UserRepository;
import org.example.entity.User;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Stateless
public class VerificationService {

    @EJB
    private UserRepository userRepository;

    @EJB
    private EmailService emailService;

    private final Duration TOKEN_VALIDITY = Duration.ofHours(24);

    public String generateVerificationToken(User user) {
        String token = UUID.randomUUID().toString();
        LocalDateTime expiry = LocalDateTime.now().plus(TOKEN_VALIDITY);

        user.setVerificationToken(token);
        user.setTokenExpiry(expiry);
        userRepository.save(user);

        return token;
    }

    public boolean verifyUser(String token) {
        Optional<User> userOpt = userRepository.findByVerificationToken(token);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            if (user.getTokenExpiry().isAfter(LocalDateTime.now())) {
                user.setVerified(true);
                user.setVerificationToken(null);
                user.setTokenExpiry(null);
                userRepository.save(user);
                return true;
            }
        }
        return false;
    }

    @Asynchronous
    public void sendVerificationEmail(User user) {
        String token = generateVerificationToken(user);
        emailService.sendVerificationEmail(user.getEmail(), token);
    }

    @Schedule(hour = "2", persistent = false)
    public void cleanupExpiredTokens() {
        List<User> usersWithExpiredTokens = userRepository.findByTokenExpiryBefore(LocalDateTime.now());

        for (User user : usersWithExpiredTokens) {
            if (!user.getVerified()) {
                user.setVerificationToken(null);
                user.setTokenExpiry(null);
                userRepository.save(user);
            }
        }
    }
}
