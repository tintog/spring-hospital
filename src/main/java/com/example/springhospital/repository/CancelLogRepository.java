package com.example.springhospital.repository;

import com.example.springhospital.model.CancelLog;
import com.example.springhospital.model.CancelLogType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class CancelLogRepository {

    private final JdbcTemplate jdbcTemplate;

    public CancelLogRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CancelLog> findAll() {
        return jdbcTemplate.query("SELECT id, patient_id, appointment_id, type, created_at FROM cancel_logs ORDER BY id", cancelLogRowMapper());
    }

    public Optional<CancelLog> findByAppointmentId(Long appointmentId) {
        List<CancelLog> logs = jdbcTemplate.query(
                "SELECT id, patient_id, appointment_id, type, created_at FROM cancel_logs WHERE appointment_id = ?",
                cancelLogRowMapper(), appointmentId
        );
        return logs.stream().findFirst();
    }

    public CancelLog save(CancelLog log) {
        jdbcTemplate.update(
                "INSERT INTO cancel_logs (id, patient_id, appointment_id, type, created_at) VALUES (?, ?, ?, ?, ?)",
                log.getId(), log.getPatientId(), log.getAppointmentId(), log.getType() == null ? null : log.getType().getCode(), Timestamp.valueOf(log.getCreatedAt())
        );
        return log;
    }

    private RowMapper<CancelLog> cancelLogRowMapper() {
        return (ResultSet rs, int rowNum) -> {
            CancelLog log = new CancelLog();
            log.setId(rs.getLong("id"));
            log.setPatientId(rs.getLong("patient_id"));
            log.setAppointmentId(rs.getLong("appointment_id"));
            log.setType(CancelLogType.fromCode(rs.getString("type")));
            Timestamp timestamp = rs.getTimestamp("created_at");
            log.setCreatedAt(timestamp == null ? LocalDateTime.now() : timestamp.toLocalDateTime());
            return log;
        };
    }
}
