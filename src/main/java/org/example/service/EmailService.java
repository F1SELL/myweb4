package org.example.service;

import jakarta.annotation.Resource;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Date;
import java.util.Properties;

@Stateless
public class EmailService {

    @Resource(lookup = "java:/mail/MyAppMailSession")
    private Session mailSession;

    public void sendVerificationEmail(String toEmail, String verificationToken) {
        try {
            MimeMessage message = new MimeMessage(mailSession);

            message.setFrom(new InternetAddress("fadin.constantine@gmail.com"));
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(toEmail));
            message.setSubject("Подтвердите ваш email адрес");
            message.setSentDate(new Date());

            String verificationLink = "http://localhost:8080/api/auth/verify?token=" + verificationToken;
            String htmlContent = createVerificationEmailHtml(verificationLink);

            message.setContent(htmlContent, "text/html; charset=utf-8");

            sendAsync(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send verification email", e);
        }
    }

    @Asynchronous
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public void sendAsync(MimeMessage message) {
        try {
            Transport.send(message);
        } catch (MessagingException e) {
        }
    }

    private String createVerificationEmailHtml(String verificationLink) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; }
                    .button { background: #007bff; color: white; padding: 12px 24px; 
                             text-decoration: none; border-radius: 4px; display: inline-block; }
                </style>
            </head>
            <body>
                <h2>Подтверждение email адреса</h2>
                <p>Для завершения регистрации нажмите на кнопку ниже:</p>
                <a href="%s" class="button">Подтвердить email</a>
                <p>Или скопируйте ссылку в браузер:</p>
                <p>%s</p>
                <p>Ссылка действительна 24 часа.</p>
            </body>
            </html>
            """.formatted(verificationLink, verificationLink);
    }
}