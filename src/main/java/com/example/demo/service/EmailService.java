package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private TemplateEngine templateEngine;

    public void sendSimpleEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        message.setFrom("j.vishuprasad23@gmail.com");
        
        mailSender.send(message);
    }

    public void sendBookingConfirmationEmail(String to, String customerName, String movieName, 
                                           String seats, String showTime, String showDate, 
                                           int totalPrice, int seatCount) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject("🎬 Booking Confirmed - " + movieName);
            helper.setFrom("noreply@moviebooking.com");
            
            // Create HTML email content
            Context context = new Context();
            context.setVariable("customerName", customerName);
            context.setVariable("movieName", movieName);
            context.setVariable("seats", seats);
            context.setVariable("showTime", showTime);
            context.setVariable("showDate", showDate);
            context.setVariable("totalPrice", totalPrice);
            context.setVariable("seatCount", seatCount);
            
            String htmlContent = templateEngine.process("email/booking-confirmation", context);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}