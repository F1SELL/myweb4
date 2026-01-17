package org.example.dao;

import org.example.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepositoryInterface extends Repository<User, Long>{
    Optional<User> findByEmail(String email);
    List<User> findActiveUsers();
    Boolean isVerified(String email);
    Optional<User> verify(Long id);
    Boolean isVerifiedById(Long userId);

    Optional<User> findByVerificationToken(String verificationToken);
    List<User> findByTokenExpiryBefore(LocalDateTime date);
}
