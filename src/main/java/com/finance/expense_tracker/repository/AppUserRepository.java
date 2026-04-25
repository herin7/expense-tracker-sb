package com.finance.expense_tracker.repository;

import com.finance.expense_tracker.model.AppUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class AppUserRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count() {
        Integer n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM app_user", Integer.class);
        return n != null ? n : 0;
    }

    public Optional<AppUser> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        List<AppUser> rows = jdbcTemplate.query(
                "SELECT id, email, password_hash, display_name, onboarding_completed, created_at FROM app_user WHERE LOWER(email) = LOWER(TRIM(?))",
                this::mapRow,
                email.trim()
        );
        return rows.stream().findFirst();
    }

    public Optional<AppUser> findById(long id) {
        List<AppUser> rows = jdbcTemplate.query(
                "SELECT id, email, password_hash, display_name, onboarding_completed, created_at FROM app_user WHERE id = ?",
                this::mapRow,
                id
        );
        return rows.stream().findFirst();
    }

    public long insert(String email, String passwordHash, String displayName, boolean onboardingCompleted) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            // Column name(s) required: H2 returns every DEFAULT column as "generated" with RETURN_GENERATED_KEYS,
            // which makes getKey() throw when created_at is also present.
            PreparedStatement ps = connection.prepareStatement(
                    """
                            INSERT INTO app_user(email, password_hash, display_name, onboarding_completed)
                            VALUES (?, ?, ?, ?)
                            """,
                    new String[] {"id"}
            );
            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, passwordHash);
            ps.setString(3, displayName != null ? displayName.trim() : null);
            ps.setBoolean(4, onboardingCompleted);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public void updateOnboardingCompleted(long userId, boolean done) {
        jdbcTemplate.update("UPDATE app_user SET onboarding_completed = ? WHERE id = ?", done, userId);
    }

    public void updateDisplayName(long userId, String displayName) {
        jdbcTemplate.update("UPDATE app_user SET display_name = ? WHERE id = ?", displayName, userId);
    }

    private AppUser mapRow(ResultSet rs, int rowNum) throws SQLException {
        AppUser u = new AppUser();
        u.setId(rs.getLong("id"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setDisplayName(rs.getString("display_name"));
        u.setOnboardingCompleted(rs.getBoolean("onboarding_completed"));
        Timestamp ts = rs.getTimestamp("created_at");
        u.setCreatedAt(ts != null ? ts.toInstant() : null);
        return u;
    }
}
