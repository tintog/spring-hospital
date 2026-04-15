package com.example.springhospital.repository;

import com.example.springhospital.model.Schedule;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ScheduleRepository {

    private final JdbcTemplate jdbcTemplate;

    public ScheduleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Schedule> findAll() {
        return jdbcTemplate.query("SELECT id, doctor_id, work_date, time_slot, max_patients, created_at FROM schedules ORDER BY id", scheduleRowMapper());
    }

    public Optional<Schedule> findById(Long id) {
        List<Schedule> schedules = jdbcTemplate.query("SELECT id, doctor_id, work_date, time_slot, max_patients, created_at FROM schedules WHERE id = ?", scheduleRowMapper(), id);
        return schedules.stream().findFirst();
    }

    public long nextId() {
        Long max = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 2000) FROM schedules", Long.class);
        return max == null ? 2001L : max + 1;
    }

    public Schedule save(Schedule schedule) {
        int updated = jdbcTemplate.update(
                "INSERT INTO schedules (id, doctor_id, work_date, time_slot, max_patients, created_at) VALUES (?, ?, ?, ?, ?, ?)",
                schedule.getId(), schedule.getDoctorId(), schedule.getWorkDate(), schedule.getTimeSlot(), schedule.getMaxPatients(), Timestamp.valueOf(schedule.getCreatedAt())
        );
        if (updated == 0) {
            throw new IllegalStateException("排班保存失败，未插入任何记录");
        }
        return schedule;
    }

    public int update(Schedule schedule) {
        return jdbcTemplate.update(
                "UPDATE schedules SET doctor_id = ?, work_date = ?, time_slot = ?, max_patients = ? WHERE id = ?",
                schedule.getDoctorId(), schedule.getWorkDate(), schedule.getTimeSlot(), schedule.getMaxPatients(), schedule.getId()
        );
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM schedules WHERE id = ?", id);
    }

    private RowMapper<Schedule> scheduleRowMapper() {
        return (ResultSet rs, int rowNum) -> {
            Schedule schedule = new Schedule();
            schedule.setId(rs.getLong("id"));
            schedule.setDoctorId(rs.getLong("doctor_id"));
            schedule.setWorkDate(rs.getDate("work_date").toLocalDate());
            schedule.setTimeSlot(rs.getString("time_slot"));
            schedule.setMaxPatients(rs.getInt("max_patients"));
            Timestamp timestamp = rs.getTimestamp("created_at");
            schedule.setCreatedAt(timestamp == null ? LocalDateTime.now() : timestamp.toLocalDateTime());
            return schedule;
        };
    }
}
