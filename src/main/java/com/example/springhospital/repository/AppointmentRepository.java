package com.example.springhospital.repository;

import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.AppointmentStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class AppointmentRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppointmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Appointment> findAll() {
        return jdbcTemplate.query("SELECT id, patient_id, slot_id, doctor_id, status, pay_amount, cancel_reason, created_at, updated_at FROM appointments ORDER BY id", appointmentRowMapper());
    }

    public Optional<Appointment> findById(Long id) {
        List<Appointment> appointments = jdbcTemplate.query("SELECT id, patient_id, slot_id, doctor_id, status, pay_amount, cancel_reason, created_at, updated_at FROM appointments WHERE id = ?", appointmentRowMapper(), id);
        return appointments.stream().findFirst();
    }

    public List<Appointment> findByPatientId(Long patientId) {
        return jdbcTemplate.query("SELECT id, patient_id, slot_id, doctor_id, status, pay_amount, cancel_reason, created_at, updated_at FROM appointments WHERE patient_id = ? ORDER BY id", appointmentRowMapper(), patientId);
    }

    public long nextId() {
        Long max = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 2000) FROM appointments", Long.class);
        return max == null ? 2001L : max + 1;
    }

    public List<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status) {
        return jdbcTemplate.query("SELECT id, patient_id, slot_id, doctor_id, status, pay_amount, cancel_reason, created_at, updated_at FROM appointments WHERE doctor_id = ? AND status = ? ORDER BY id", appointmentRowMapper(), doctorId, status == null ? null : status.getCode());
    }

    public Appointment save(Appointment appointment) {
        int updated = jdbcTemplate.update(
                "INSERT INTO appointments (id, patient_id, slot_id, doctor_id, status, pay_amount, cancel_reason, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                appointment.getId(), appointment.getPatientId(), appointment.getSlotId(), appointment.getDoctorId(), appointment.getStatus() == null ? null : appointment.getStatus().getCode(), appointment.getPayAmount(), appointment.getCancelReason(), Timestamp.valueOf(appointment.getCreatedAt()), Timestamp.valueOf(appointment.getUpdatedAt())
        );
        if (updated == 0) {
            throw new IllegalStateException("预约保存失败，未插入任何记录");
        }
        return appointment;
    }

    public int update(Appointment appointment) {
        return jdbcTemplate.update(
                "UPDATE appointments SET status = ?, pay_amount = ?, cancel_reason = ?, updated_at = ? WHERE id = ?",
                appointment.getStatus() == null ? null : appointment.getStatus().getCode(), appointment.getPayAmount(), appointment.getCancelReason(), Timestamp.valueOf(appointment.getUpdatedAt()), appointment.getId()
        );
    }

    private RowMapper<Appointment> appointmentRowMapper() {
        return (ResultSet rs, int rowNum) -> {
            Appointment appointment = new Appointment();
            appointment.setId(rs.getLong("id"));
            appointment.setPatientId(rs.getLong("patient_id"));
            appointment.setSlotId(rs.getLong("slot_id"));
            appointment.setDoctorId(rs.getLong("doctor_id"));
            appointment.setStatus(AppointmentStatus.fromCode(rs.getString("status")));
            appointment.setPayAmount(rs.getBigDecimal("pay_amount") == null ? BigDecimal.ZERO : rs.getBigDecimal("pay_amount"));
            appointment.setCancelReason(rs.getString("cancel_reason"));
            Timestamp createdAt = rs.getTimestamp("created_at");
            Timestamp updatedAt = rs.getTimestamp("updated_at");
            appointment.setCreatedAt(createdAt == null ? LocalDateTime.now() : createdAt.toLocalDateTime());
            appointment.setUpdatedAt(updatedAt == null ? LocalDateTime.now() : updatedAt.toLocalDateTime());
            return appointment;
        };
    }
}
