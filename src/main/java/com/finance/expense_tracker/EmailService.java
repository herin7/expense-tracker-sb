package com.finance.expense_tracker;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String message) {
        try {


            SimpleMailMessage mail = new SimpleMailMessage();

            mail.setTo("shuklakavya1604@gmail.com");   // receiver
            mail.setFrom("shuklakavya1604@gmail.com"); // sender

            mail.setSubject("Expense Alert 🚨");
            mail.setText(message);

            mailSender.send(mail);

            System.out.println("✅ Email sent successfully");

        } catch (Exception e) {
            System.out.println("❌ Email failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}