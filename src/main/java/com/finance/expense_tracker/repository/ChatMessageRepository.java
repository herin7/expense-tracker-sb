package com.finance.expense_tracker.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public class ChatMessageRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChatMessageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(String conversationKey, String role, String content) {
        jdbcTemplate.update(
                "INSERT INTO chat_message (conversation_key, role, content, created_at) VALUES (?, ?, ?, ?)",
                conversationKey, role, content, Timestamp.valueOf(LocalDateTime.now())
        );
    }

    /**
     * Returns the most recent {@code limit} messages for the conversation,
     * ordered oldest-first so they can be passed directly to an LLM.
     */
    public List<Map<String, String>> findRecent(String conversationKey, int limit) {
        return jdbcTemplate.query(
                """
                SELECT role, content FROM (
                    SELECT role, content, created_at FROM chat_message
                    WHERE conversation_key = ?
                    ORDER BY created_at DESC
                    LIMIT ?
                ) sub ORDER BY created_at ASC
                """,
                (rs, i) -> Map.of("role", rs.getString("role"), "content", rs.getString("content")),
                conversationKey, limit
        );
    }

    public void clearConversation(String conversationKey) {
        jdbcTemplate.update("DELETE FROM chat_message WHERE conversation_key = ?", conversationKey);
    }
}
