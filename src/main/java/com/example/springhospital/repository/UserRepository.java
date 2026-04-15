package com.example.springhospital.repository;

import com.example.springhospital.model.RoleType;
import com.example.springhospital.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<User> findByPhone(String phone) {
        List<User> users = jdbcTemplate.query("SELECT * FROM users WHERE phone = ?", userRowMapper(), phone);
        return users.stream().findFirst();
    }

    public Optional<User> findById(Long id) {
        List<User> users = jdbcTemplate.query("SELECT * FROM users WHERE id = ?", userRowMapper(), id);
        return users.stream().findFirst();
    }

    public boolean existsByPhone(String phone) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM users WHERE phone = ?", Integer.class, phone);
        return count != null && count > 0;
    }

    public long nextId() {
        Long max = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 1000) FROM users", Long.class);
        return max == null ? 1001L : max + 1;
    }

    public void save(User user) {
        LocalDateTime createdAt = user.getCreatedAt() == null ? LocalDateTime.now() : user.getCreatedAt();
        int updated = jdbcTemplate.update(
                "INSERT INTO users (id, username, phone, password, role, real_name, id_card, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                user.getId(),
                user.getUsername(),
                user.getPhone(),
                user.getPassword(),
                user.getRole() == null ? null : user.getRole().name(),
                user.getRealName(),
                user.getIdCard(),
                user.getStatus(),
                createdAt
        );
        if (updated == 0) {
            throw new IllegalStateException("用户保存失败，未插入任何记录");
        }
    }

    public int update(User user) {
        return jdbcTemplate.update(
                "UPDATE users SET username = ?, phone = ?, password = ?, role = ?, real_name = ?, id_card = ?, status = ? WHERE id = ?",
                user.getUsername(),
                user.getPhone(),
                user.getPassword(),
                user.getRole() == null ? null : user.getRole().name(),
                user.getRealName(),
                user.getIdCard(),
                user.getStatus(),
                user.getId()
        );
    }

    private RowMapper<User> userRowMapper() {
        return new RowMapper<>() {
            @Override
            public User mapRow(ResultSet rs, int rowNum) throws SQLException {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setPhone(rs.getString("phone"));
                user.setPassword(rs.getString("password"));
                String roleValue = rs.getString("role");
                user.setRole(parseRole(roleValue));
                user.setRealName(rs.getString("real_name"));
                user.setIdCard(rs.getString("id_card"));
                user.setStatus(rs.getInt("status"));
                java.sql.Timestamp createdAt = rs.getTimestamp("created_at");
                user.setCreatedAt(createdAt == null ? LocalDateTime.now() : createdAt.toLocalDateTime());
                return user;
            }
        };
    }

    private RoleType parseRole(String roleValue) {
        if (roleValue == null || roleValue.isBlank()) {
            return RoleType.PATIENT;
        }
        try {
            return RoleType.valueOf(roleValue.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return RoleType.PATIENT;
        }
    }
}
