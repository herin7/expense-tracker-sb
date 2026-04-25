package com.finance.expense_tracker.repository;

import com.finance.expense_tracker.model.UserProfile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class UserProfileRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserProfileRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<UserProfile> findById(long id) {
        return jdbcTemplate.query(
                "SELECT id, salary, city, family_size FROM user_profile WHERE id = ?",
                this::mapOne,
                id
        ).stream().findFirst();
    }

    public void insert(long userId, double salary, String city, int familySize) {
        jdbcTemplate.update(
                "INSERT INTO user_profile(id, salary, city, family_size) VALUES (?, ?, ?, ?)",
                userId,
                salary,
                city,
                familySize
        );
    }

    public void update(long userId, double salary, String city, int familySize) {
        jdbcTemplate.update(
                "UPDATE user_profile SET salary = ?, city = ?, family_size = ? WHERE id = ?",
                salary,
                city,
                familySize,
                userId
        );
    }

    private UserProfile mapOne(ResultSet rs, int rowNum) throws SQLException {
        UserProfile u = new UserProfile();
        u.setId(rs.getLong("id"));
        u.setSalary(rs.getDouble("salary"));
        u.setCity(rs.getString("city"));
        u.setFamilySize(rs.getInt("family_size"));
        return u;
    }
}
