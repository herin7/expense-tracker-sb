package com.finance.expense_tracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Thin wrapper around OpenAI and Anthropic chat-completion APIs.
 * API keys are resolved from app_settings DB first, then env/properties fallback.
 * Provider selection: prefers OpenAI by default; set LLM_CHAT_PROVIDER=anthropic to prefer Claude.
 */
@Service
public class LlmService {

    private static final Logger log = LoggerFactory.getLogger(LlmService.class);

    @Value("${openai.api.key:${OPENAI_API_KEY:}}")
    private String openaiKey;

    @Value("${anthropic.api.key:${ANTHROPIC_API_KEY:}}")
    private String anthropicKey;

    @Value("${llm.chat.provider:${LLM_CHAT_PROVIDER:auto}}")
    private String preferredProvider;

    private final RestTemplate restTemplate;
    private final JdbcTemplate jdbcTemplate;

    public LlmService(RestTemplate restTemplate, JdbcTemplate jdbcTemplate) {
        this.restTemplate = restTemplate;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Send a list of {role, content} messages and return the assistant reply.
     * Returns null if no provider is configured or both fail.
     */
    public String chat(List<Map<String, String>> messages) {
        return chatWithProvider(messages, preferredProvider);
    }

    public String chatWithProvider(List<Map<String, String>> messages, String provider) {
        String oai = resolveOpenaiKey();
        String ant = resolveAnthropicKey();

        if ("anthropic".equalsIgnoreCase(provider) && !ant.isBlank()) {
            String result = callAnthropic(messages, ant);
            if (result != null) return result;
        }
        if ("openai".equalsIgnoreCase(provider) && !oai.isBlank()) {
            String result = callOpenAI(messages, oai);
            if (result != null) return result;
        }
        if (!oai.isBlank()) {
            String result = callOpenAI(messages, oai);
            if (result != null) return result;
        }
        if (!ant.isBlank()) {
            return callAnthropic(messages, ant);
        }
        return null;
    }

    public boolean isAvailable() {
        return !resolveOpenaiKey().isBlank() || !resolveAnthropicKey().isBlank();
    }

    public String resolveOpenaiKey() {
        String fromDb = getSetting("openai_api_key");
        return fromDb.isBlank() ? openaiKey : fromDb;
    }

    public String resolveAnthropicKey() {
        String fromDb = getSetting("anthropic_api_key");
        return fromDb.isBlank() ? anthropicKey : fromDb;
    }

    @SuppressWarnings("unchecked")
    private String callOpenAI(List<Map<String, String>> messages, String key) {
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.setBearerAuth(key);
            Map<String, Object> body = Map.of(
                    "model", "gpt-4o-mini",
                    "messages", messages,
                    "max_tokens", 512
            );
            ResponseEntity<Map> resp = restTemplate.postForEntity(
                    "https://api.openai.com/v1/chat/completions",
                    new HttpEntity<>(body, h), Map.class
            );
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                List<Map<String, Object>> choices =
                        (List<Map<String, Object>>) resp.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
                    return (String) msg.get("content");
                }
            }
        } catch (Exception e) {
            log.error("OpenAI call failed: {}", e.getMessage());
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private String callAnthropic(List<Map<String, String>> messages, String key) {
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.set("x-api-key", key);
            h.set("anthropic-version", "2023-06-01");

            String systemPrompt = null;
            List<Map<String, String>> filtered = new ArrayList<>();
            for (Map<String, String> m : messages) {
                if ("system".equals(m.get("role"))) {
                    systemPrompt = m.get("content");
                } else {
                    filtered.add(m);
                }
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", "claude-haiku-4-5");
            body.put("max_tokens", 512);
            if (systemPrompt != null) body.put("system", systemPrompt);
            body.put("messages", filtered);

            ResponseEntity<Map> resp = restTemplate.postForEntity(
                    "https://api.anthropic.com/v1/messages",
                    new HttpEntity<>(body, h), Map.class
            );
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                List<Map<String, Object>> content =
                        (List<Map<String, Object>>) resp.getBody().get("content");
                if (content != null && !content.isEmpty()) {
                    return (String) content.get(0).get("text");
                }
            }
        } catch (Exception e) {
            log.error("Anthropic call failed: {}", e.getMessage());
        }
        return null;
    }

    private String getSetting(String key) {
        try {
            String v = jdbcTemplate.queryForObject(
                    "SELECT setting_value FROM app_settings WHERE setting_key = ?",
                    String.class, key);
            return v != null ? v : "";
        } catch (Exception e) {
            return "";
        }
    }
}
