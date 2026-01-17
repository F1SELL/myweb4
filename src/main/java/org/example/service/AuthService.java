package org.example.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ws.rs.core.Response;
import org.example.dao.UserRepository;
import org.example.dto.AuthResponse;
import org.example.dto.RegisterResponse;
import org.example.entity.RefreshToken;
import org.example.entity.User;
import org.example.exception.EmailAlreadyExistsException;
import org.example.exception.InvalidPassword;
import org.example.exception.UnverifiedEmail;
import org.example.exception.UserNotFoundException;
import org.example.tools.Answer;
import org.example.tools.PasswordEncoder;

import java.awt.image.RescaleOp;

@Stateless
public class AuthService {


    @EJB
    private UserRepository userRepository;

    @EJB
    private RefreshTokenService refreshTokenService;

    @EJB
    private PasswordEncoder passwordEncoder;

    @EJB
    private VerificationService verificationService;

    @EJB
    private JWTService jwtService;

    @EJB
    private EmailService emailService;

    public AuthResponse authUser(String email, String password){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail("Пользователь с таким email не найден"));



        if (!passwordEncoder.matches(password, user.getPassword())){
            throw InvalidPassword.withEmail(email);
        }

        if (!user.getVerified()){
            throw new UnverifiedEmail("Подтвердите ваш email!");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user).getToken();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(15*60L)
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    public RegisterResponse registerUser(String email, String name, String password){
        if (userRepository.findByEmail(email).isPresent()){
            throw new EmailAlreadyExistsException(email);
        }
        User user = User.builder()
                .email(email)
                .name(name)
                .password(passwordEncoder.encode(password))
                .verified(false)
                .build();

        String verificationToken = verificationService.generateVerificationToken(user);
        emailService.sendVerificationEmail(email, verificationToken);
        return RegisterResponse.builder()
                .email(email)
                .message("Регистрация пройдена! Подтвердите указанную почту")
                .build();
    }

    public void logout(String refreshToken){
        refreshTokenService.revokeToken(refreshToken);
    }



}
