package com.finance.expense_tracker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

@Service
public class EmailService {

    @Value("${brevo.api.key}")
    private String brevoApiKey;

    public void sendEmail(String message) {
        System.out.println("🚫 Email disabled temporarily");

        try {

            RestTemplate restTemplate = new RestTemplate();

            String url = "https://api.brevo.com/v3/smtp/email";

            HttpHeaders headers = new HttpHeaders();
            headers.set("api-key", brevoApiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();

            Map<String, String> sender = new HashMap<>();
            sender.put("email", "shuklakavya1604@gmail.com");
            sender.put("name", "Expense App");

            List<Map<String, String>> to = new ArrayList<>();
            Map<String, String> recipient = new HashMap<>();
            recipient.put("email", "shuklakavya1604@gmail.com");
            to.add(recipient);

            body.put("sender", sender);
            body.put("to", to);
            body.put("subject", "Expense Alert 🚨");
            body.put("htmlContent", "<p>" + message + "</p>");

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(body, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);

            System.out.println("✅ Email sent: " + response.getBody());

        } catch (Exception e) {
            System.out.println("❌ Email failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}