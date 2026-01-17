package org.example.dao;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.transaction.Transactional;
import org.example.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Stateless
@LocalBean
public class UserRepository extends BaseRepository<User, Long> implements UserRepositoryInterface{

    public UserRepository(){
        super(User.class);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.email=?1", User.class)
                .setParameter(1, email)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<User> findActiveUsers() {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.verified = true", User.class)
                .getResultList();
    }

    @Override
    public Boolean isVerified(String email) {
        return findByEmail(email)
                .map(User::getVerified)
                .orElse(false);
    }

    @Override
    public Optional<User> findByVerificationToken(String verificationToken) {
        return entityManager.createQuery(
                        "SELECT u FROM User u WHERE u.verificationToken = :token", User.class)
                .setParameter("token", verificationToken)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<User> findByTokenExpiryBefore(LocalDateTime date) {
        return entityManager.createQuery(
                        "SELECT u FROM User u WHERE u.tokenExpiry < :date", User.class)
                .setParameter("date", date)
                .getResultList();
    }

    @Override
    public Boolean isVerifiedById(Long userId){
        return findById(userId)
                .map(User::getVerified)
                .orElse(false);
    }

    @Transactional
    public Optional<User> verify(Long id) {
        Optional<User> userOpt = findById(id);
        userOpt.ifPresent(user -> {
            user.setVerified(true);
        });
        return userOpt;
    }
}
