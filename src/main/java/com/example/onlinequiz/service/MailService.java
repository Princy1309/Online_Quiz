package com.example.onlinequiz.service;

import com.example.onlinequiz.entity.Attempt;
import com.example.onlinequiz.entity.User;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private final JavaMailSender mailSender;
    private final String fromAddress = "no-reply@onlinequiz.local";

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendRegistrationEmail(User user) {
        if (user == null || user.getEmail() == null)
            return;
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(fromAddress);
        msg.setTo(user.getEmail());
        msg.setSubject("Welcome to Online Quiz");
        msg.setText("Hi " + (user.getName() == null ? "" : user.getName()) + ",\n\n"
                + "Welcome to Online Quiz! You can now login using your email.\n\n"
                + "Regards,\nOnline Quiz Team");
        mailSender.send(msg);
    }

    public void sendResultEmail(Attempt attempt) {
        if (attempt.getUser() == null || attempt.getUser().getEmail() == null)
            return;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(attempt.getUser().getEmail());
        message.setSubject("Quiz Result - " + attempt.getQuiz().getTitle());
        message.setText("Dear " + attempt.getUser().getName() + ",\n\n"
                + "Your quiz '" + attempt.getQuiz().getTitle() + "' is completed.\n"
                + "Your score: " + attempt.getScore() + "/" + attempt.getMaxScore() + "\n\n"
                + "Thank you for participating!");

        mailSender.send(message);
    }
}
