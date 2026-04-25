package com.finance.expense_tracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final long MIN_GAP_MS = 60_000L;

    @Value("${brevo.api.key:${BREVO_API_KEY:}}")
    private String brevoApiKey;

    @Value("${notification.sender.email:${NOTIFICATION_SENDER_EMAIL:noreply@flowspend.local}}")
    private String senderEmail;

    @Value("${notification.sender.name:${NOTIFICATION_SENDER_NAME:FlowSpend}}")
    private String senderName;

    @Value("${notification.recipient.email:${NOTIFICATION_RECIPIENT_EMAIL:}}")
    private String recipientEmail;

    private final RestTemplate restTemplate;
    private final JdbcTemplate jdbcTemplate;

    public EmailService(RestTemplate restTemplate, JdbcTemplate jdbcTemplate) {
        this.restTemplate = restTemplate;
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean isEnabled() {
        return "true".equalsIgnoreCase(getSetting("email_notifications_enabled"));
    }

    public boolean sendAlertEmail(String subject, String htmlBody) {
        String key = resolveKey();
        String to = resolveRecipient();
        if (key.isBlank() || to.isBlank() || !rateLimitOk()) {
            return false;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("api-key", key);

        Map<String, Object> payload = Map.of(
                "sender", Map.of("name", senderName, "email", senderEmail),
                "to", List.of(Map.of("email", to)),
                "subject", subject,
                "htmlContent", htmlBody
        );

        try {
            ResponseEntity<String> resp = restTemplate.postForEntity(
                    "https://api.brevo.com/v3/smtp/email",
                    new HttpEntity<>(payload, headers),
                    String.class
            );
            if (resp.getStatusCode().is2xxSuccessful()) {
                saveSetting("last_brevo_request_at", String.valueOf(Instant.now().toEpochMilli()));
                return true;
            }
        } catch (Exception e) {
            log.warn("Brevo send failed: {}", e.getMessage());
        }
        return false;
    }

    public String getSetting(String key) {
        try {
            String v = jdbcTemplate.queryForObject(
                    "SELECT setting_value FROM app_settings WHERE setting_key = ?",
                    String.class, key);
            return v != null ? v : "";
        } catch (Exception e) {
            return "";
        }
    }

    public void saveSetting(String key, String value) {
        int updated = jdbcTemplate.update(
                "UPDATE app_settings SET setting_value = ? WHERE setting_key = ?", value, key);
        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO app_settings (setting_key, setting_value) VALUES (?, ?)", key, value);
        }
    }

    private boolean rateLimitOk() {
        String raw = getSetting("last_brevo_request_at");
        long last = 0L;
        try {
            last = Long.parseLong(raw);
        } catch (Exception ignored) {
        }
        return (Instant.now().toEpochMilli() - last) >= MIN_GAP_MS;
    }

    private String resolveKey() {
        String fromDb = getSetting("brevo_api_key");
        return fromDb.isBlank() ? brevoApiKey : fromDb;
    }

    private String resolveRecipient() {
        String fromDb = getSetting("notification_recipient_email");
        return fromDb.isBlank() ? recipientEmail : fromDb;
    }
}
