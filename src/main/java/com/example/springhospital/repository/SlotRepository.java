package com.example.springhospital.repository;

import com.example.springhospital.model.Slot;
import com.example.springhospital.model.SlotStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class SlotRepository {

    private final JdbcTemplate jdbcTemplate;

    public SlotRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Slot> findAll() {
        return jdbcTemplate.query("SELECT id, schedule_id, start_time, end_time, status, version, created_at FROM slots ORDER BY id", slotRowMapper());
    }

    public List<Slot> findByScheduleId(Long scheduleId) {
        return jdbcTemplate.query("SELECT id, schedule_id, start_time, end_time, status, version, created_at FROM slots WHERE schedule_id = ? ORDER BY id", slotRowMapper(), scheduleId);
    }

    public Optional<Slot> findById(Long id) {
        List<Slot> slots = jdbcTemplate.query("SELECT id, schedule_id, start_time, end_time, status, version, created_at FROM slots WHERE id = ?", slotRowMapper(), id);
        return slots.stream().findFirst();
    }

    public long nextId() {
        Long max = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 2000) FROM slots", Long.class);
        return max == null ? 2001L : max + 1;
    }

    public Slot save(Slot slot) {
        int updated = jdbcTemplate.update(
                "INSERT INTO slots (id, schedule_id, start_time, end_time, status, version, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                slot.getId(), slot.getScheduleId(), Timestamp.valueOf(slot.getStartTime()), Timestamp.valueOf(slot.getEndTime()), slot.getStatus() == null ? null : slot.getStatus().getCode(), slot.getVersion(), Timestamp.valueOf(slot.getCreatedAt())
        );
        if (updated == 0) {
            throw new IllegalStateException("号源保存失败，未插入任何记录");
        }
        return slot;
    }

    public int updateStatus(Long id, SlotStatus status, Long version) {
        int updated = jdbcTemplate.update(
                "UPDATE slots SET status = ?, version = version + 1 WHERE id = ? AND version = ?",
                status == null ? null : status.getCode(), id, version
        );
        if (updated == 0) {
            throw new IllegalStateException("号源状态更新失败，可能已被其他请求修改");
        }
        return updated;
    }

    public int deleteByScheduleId(Long scheduleId) {
        return jdbcTemplate.update("DELETE FROM slots WHERE schedule_id = ?", scheduleId);
    }

    private RowMapper<Slot> slotRowMapper() {
        return (ResultSet rs, int rowNum) -> {
            Slot slot = new Slot();
            slot.setId(rs.getLong("id"));
            slot.setScheduleId(rs.getLong("schedule_id"));
            slot.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
            slot.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
            slot.setStatus(SlotStatus.fromCode(rs.getInt("status")));
            slot.setVersion(rs.getLong("version"));
            Timestamp timestamp = rs.getTimestamp("created_at");
            slot.setCreatedAt(timestamp == null ? LocalDateTime.now() : timestamp.toLocalDateTime());
            return slot;
        };
    }
}
