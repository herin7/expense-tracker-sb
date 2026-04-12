package com.finance.expense_tracker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class EmailService {

    @Value("${SENDGRID_API_KEY}")
    private String apiKey;

    public void sendEmail(String message) {
        try {
            System.out.println("📧 Sending email via SendGrid...");

            URL url = new URL("https://api.sendgrid.com/v3/mail/send");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String json = "{"
                    + "\"personalizations\": [{\"to\": [{\"email\": \"shuklakavya1604@gmail.com\"}]}],"
                    + "\"from\": {\"email\": \"shuklakavya1604@gmail.com\"},"
                    + "\"subject\": \"Expense Alert 🚨\","
                    + "\"content\": [{\"type\": \"text/plain\", \"value\": \"" + message + "\"}]"
                    + "}";

            OutputStream os = conn.getOutputStream();
            os.write(json.getBytes());
            os.flush();

            int responseCode = conn.getResponseCode();

            if (responseCode == 202) {
                System.out.println("✅ Email sent successfully via SendGrid");
            } else {
                System.out.println("❌ Email failed: " + responseCode);
            }

        } catch (Exception e) {
            System.out.println("❌ Email failed: " + e.getMessage());
        }
    }
}