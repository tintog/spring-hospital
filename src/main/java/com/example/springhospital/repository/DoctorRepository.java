package com.example.springhospital.repository;

import com.example.springhospital.model.Doctor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class DoctorRepository {

    private final JdbcTemplate jdbcTemplate;

    public DoctorRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Doctor> findAll() {
        return jdbcTemplate.query("SELECT id, user_id, department_id, title, specialty, created_at FROM doctors ORDER BY id", doctorRowMapper());
    }

    public Optional<Doctor> findById(Long id) {
        List<Doctor> doctors = jdbcTemplate.query("SELECT id, user_id, department_id, title, specialty, created_at FROM doctors WHERE id = ?", doctorRowMapper(), id);
        return doctors.stream().findFirst();
    }

    public Doctor save(Doctor doctor) {
        Timestamp createdAt = doctor.getCreatedAt() == null ? Timestamp.valueOf(LocalDateTime.now()) : Timestamp.valueOf(doctor.getCreatedAt());
        jdbcTemplate.update(
                "INSERT INTO doctors (id, user_id, department_id, title, specialty, created_at) VALUES (?, ?, ?, ?, ?, ?)",
                doctor.getId(), doctor.getUserId(), doctor.getDepartmentId(), doctor.getTitle(), doctor.getSpecialty(), createdAt
        );
        return doctor;
    }

    public int update(Doctor doctor) {
        return jdbcTemplate.update(
                "UPDATE doctors SET user_id = ?, department_id = ?, title = ?, specialty = ? WHERE id = ?",
                doctor.getUserId(), doctor.getDepartmentId(), doctor.getTitle(), doctor.getSpecialty(), doctor.getId()
        );
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM doctors WHERE id = ?", id);
    }

    private RowMapper<Doctor> doctorRowMapper() {
        return (ResultSet rs, int rowNum) -> {
            Doctor doctor = new Doctor();
            doctor.setId(rs.getLong("id"));
            doctor.setUserId((Long) rs.getObject("user_id"));
            doctor.setDepartmentId(rs.getLong("department_id"));
            doctor.setTitle(rs.getString("title"));
            doctor.setSpecialty(rs.getString("specialty"));
            Timestamp timestamp = rs.getTimestamp("created_at");
            doctor.setCreatedAt(timestamp == null ? LocalDateTime.now() : timestamp.toLocalDateTime());
            return doctor;
        };
    }
}
