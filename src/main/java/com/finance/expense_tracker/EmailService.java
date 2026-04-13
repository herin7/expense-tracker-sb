package com.finance.expense_tracker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

@Service
public class EmailService {

    @Value("${brevo.api.key:dummy_key}")
    private String brevoApiKey;

    public void sendEmail(String message) {

        System.out.println("📨 Sending expense alert email...");

        try {
            RestTemplate restTemplate = new RestTemplate();

            String url = "https://api.brevo.com/v3/smtp/email";

            HttpHeaders headers = new HttpHeaders();
            headers.set("api-key", brevoApiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Request body
            Map<String, Object> requestBody = new HashMap<>();

            // Sender details
            Map<String, String> senderDetails = new HashMap<>();
            senderDetails.put("email", "shuklakavya1604@gmail.com");
            senderDetails.put("name", "Expense App");

            // Recipient details
            Map<String, String> recipientDetails = new HashMap<>();
            recipientDetails.put("email", "shuklakavya1604@gmail.com");

            List<Map<String, String>> recipients = new ArrayList<>();
            recipients.add(recipientDetails);

            // Email content
            requestBody.put("sender", senderDetails);
            requestBody.put("to", recipients);
            requestBody.put("subject", "Expense Update Notification");
            requestBody.put("htmlContent", "<p>" + message + "</p>");

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);

            System.out.println("✅ Email sent successfully: " + response.getBody());

        } catch (Exception e) {
            System.out.println("❌ Failed to send email: " + e.getMessage());
            e.printStackTrace();
        }
    }
}