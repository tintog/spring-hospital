package com.example.springhospital.service.impl;

import com.example.springhospital.dto.AppointmentAdminQuery;
import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.BlacklistEntry;
import com.example.springhospital.model.Slot;
import com.example.springhospital.repository.AppointmentRepository;
import com.example.springhospital.repository.BlacklistRepository;
import com.example.springhospital.repository.CancelLogRepository;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.repository.SlotRepository;
import com.example.springhospital.service.AdminPortalService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminPortalServiceImpl implements AdminPortalService {

    private static final String STATUS_CANCELLED = "已取消";

    private final AppointmentRepository appointmentRepository;
    private final SlotRepository slotRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final ScheduleRepository scheduleRepository;
    private final CancelLogRepository cancelLogRepository;
    private final BlacklistRepository blacklistRepository;

    public AdminPortalServiceImpl(AppointmentRepository appointmentRepository,
                                  SlotRepository slotRepository,
                                  DepartmentRepository departmentRepository,
                                  DoctorRepository doctorRepository,
                                  ScheduleRepository scheduleRepository,
                                  CancelLogRepository cancelLogRepository,
                                  BlacklistRepository blacklistRepository) {
        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.scheduleRepository = scheduleRepository;
        this.cancelLogRepository = cancelLogRepository;
        this.blacklistRepository = blacklistRepository;
    }

    @Override
    public List<Appointment> listAppointments(AppointmentAdminQuery query) {
        return appointmentRepository.findAll().stream()
                .filter(item -> query == null || query.getDoctorId() == null || query.getDoctorId().equals(item.getDoctorId()))
                .filter(item -> query == null || query.getPatientId() == null || query.getPatientId().equals(item.getPatientId()))
                .filter(item -> query == null || query.getStatus() == null || query.getStatus().equals(item.getStatus()))
                .toList();
    }

    @Override
    public Appointment cancelAppointment(Long adminUserId, Long appointmentId, String cancelReason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));
        if (STATUS_CANCELLED.equals(appointment.getStatus())) {
            throw new IllegalArgumentException("预约已经取消");
        }
        Slot slot = slotRepository.findByScheduleId(appointment.getSlotId()).stream().findFirst().orElse(null);
        if (slot != null) {
            slot.setStatus(0);
        }
        appointment.setStatus(STATUS_CANCELLED);
        appointment.setCancelReason(cancelReason == null || cancelReason.trim().isEmpty() ? "管理员取消" : cancelReason);
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentRepository.update(appointment);
        return appointment;
    }

    @Override
    public Map<String, Long> statistics() {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("departmentCount", (long) departmentRepository.findAll().size());
        result.put("doctorCount", (long) doctorRepository.findAll().size());
        result.put("scheduleCount", (long) scheduleRepository.findAll().size());
        result.put("slotCount", (long) slotRepository.findAll().size());
        result.put("appointmentCount", (long) appointmentRepository.findAll().size());
        result.put("cancelEventCount", (long) cancelLogRepository.findAll().size());
        result.put("blacklistCount", (long) blacklistRepository.findAll().size());
        return result;
    }

    @Override
    public List<String> blacklists() {
        return blacklistRepository.findAll().stream()
                .map(entry -> "blacklist:" + entry.getPatientId() + ":" + entry.getReason())
                .toList();
    }

    @Override
    public List<String> auditEvents() {
        return cancelLogRepository.findAll().stream()
                .map(log -> log.getType() + ":" + log.getPatientId() + ":" + log.getAppointmentId())
                .toList();
    }
}
