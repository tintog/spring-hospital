package com.example.springhospital.repository;

import com.example.springhospital.model.BlacklistEntry;
import com.example.springhospital.model.BlacklistStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class BlacklistRepository {

    private final JdbcTemplate jdbcTemplate;

    public BlacklistRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<BlacklistEntry> findAll() {
        return jdbcTemplate.query("SELECT id, patient_id, status, reason, created_at, updated_at FROM blacklists ORDER BY id", blacklistRowMapper());
    }

    public Optional<BlacklistEntry> findByPatientId(Long patientId) {
        List<BlacklistEntry> entries = jdbcTemplate.query(
                "SELECT id, patient_id, status, reason, created_at, updated_at FROM blacklists WHERE patient_id = ?",
                blacklistRowMapper(), patientId
        );
        return entries.stream().findFirst();
    }

    public BlacklistEntry save(BlacklistEntry entry) {
        jdbcTemplate.update(
                "INSERT INTO blacklists (id, patient_id, status, reason, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)",
                entry.getId(), entry.getPatientId(), entry.getStatus() == null ? null : entry.getStatus().getCode(), entry.getReason(), Timestamp.valueOf(entry.getCreatedAt()), Timestamp.valueOf(entry.getUpdatedAt())
        );
        return entry;
    }

    public int update(BlacklistEntry entry) {
        return jdbcTemplate.update(
                "UPDATE blacklists SET status = ?, reason = ?, updated_at = ? WHERE patient_id = ?",
                entry.getStatus() == null ? null : entry.getStatus().getCode(), entry.getReason(), Timestamp.valueOf(entry.getUpdatedAt()), entry.getPatientId()
        );
    }

    public int deleteByPatientId(Long patientId) {
        return jdbcTemplate.update("DELETE FROM blacklists WHERE patient_id = ?", patientId);
    }

    public boolean existsByPatientId(Long patientId) {
        return findByPatientId(patientId).isPresent();
    }

    private RowMapper<BlacklistEntry> blacklistRowMapper() {
        return (ResultSet rs, int rowNum) -> {
            BlacklistEntry entry = new BlacklistEntry();
            entry.setId(rs.getLong("id"));
            entry.setPatientId(rs.getLong("patient_id"));
            entry.setStatus(BlacklistStatus.fromCode(rs.getString("status")));
            entry.setReason(rs.getString("reason"));
            Timestamp createdAt = rs.getTimestamp("created_at");
            Timestamp updatedAt = rs.getTimestamp("updated_at");
            entry.setCreatedAt(createdAt == null ? LocalDateTime.now() : createdAt.toLocalDateTime());
            entry.setUpdatedAt(updatedAt == null ? LocalDateTime.now() : updatedAt.toLocalDateTime());
            return entry;
        };
    }
}
