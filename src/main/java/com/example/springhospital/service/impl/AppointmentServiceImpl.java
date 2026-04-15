package com.example.springhospital.service.impl;

import com.example.springhospital.dto.AppointmentRequest;
import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.Slot;
import com.example.springhospital.repository.AppointmentRepository;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.repository.SlotRepository;
import com.example.springhospital.service.AppointmentService;
import com.example.springhospital.service.BlacklistService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private static final String STATUS_WAIT_PAY = "待支付";
    private static final String STATUS_WAIT_VISIT = "待就诊";
    private static final String STATUS_FINISHED = "已完成";
    private static final String STATUS_CANCELLED = "已取消";

    private final AppointmentRepository appointmentRepository;
    private final SlotRepository slotRepository;
    private final ScheduleRepository scheduleRepository;
    private final BlacklistService blacklistService;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, SlotRepository slotRepository, ScheduleRepository scheduleRepository, BlacklistService blacklistService) {
        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
        this.scheduleRepository = scheduleRepository;
        this.blacklistService = blacklistService;
    }

    @Override
    public Appointment create(Long patientId, AppointmentRequest request) {
        if (patientId == null) {
            throw new IllegalArgumentException("未登录患者不能预约");
        }
        if (request == null || request.getSlotId() == null) {
            throw new IllegalArgumentException("号源不能为空");
        }
        Slot slot = findAvailableSlot(request.getSlotId());
        if (blacklistService.isBlacklisted(patientId)) {
            throw new IllegalArgumentException("当前账户已被拉黑，无法预约");
        }

        slotRepository.updateStatus(slot.getId(), 1, slot.getVersion());
        Appointment appointment = new Appointment();
        appointment.setId(InMemoryHospitalRepository.nextId());
        appointment.setPatientId(patientId);
        appointment.setSlotId(slot.getId());
        appointment.setDoctorId(findDoctorIdBySlot(slot.getScheduleId()));
        appointment.setStatus(STATUS_WAIT_PAY);
        appointment.setPayAmount(request.getPayAmount() == null ? new java.math.BigDecimal("20.00") : request.getPayAmount());
        appointment.setCreatedAt(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentRepository.save(appointment);
        return appointment;
    }

    @Override
    public Appointment pay(Long patientId, Long appointmentId) {
        Appointment appointment = findOwnedAppointment(patientId, appointmentId);
        if (!STATUS_WAIT_PAY.equals(appointment.getStatus())) {
            throw new IllegalArgumentException("当前预约不可支付");
        }
        Slot slot = findSlot(appointment.getSlotId());
        slotRepository.updateStatus(slot.getId(), 2, slot.getVersion());
        appointment.setStatus(STATUS_WAIT_VISIT);
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentRepository.update(appointment);
        return appointment;
    }

    @Override
    public Appointment cancel(Long patientId, Long appointmentId, String cancelReason) {
        Appointment appointment = findOwnedAppointment(patientId, appointmentId);
        if (STATUS_FINISHED.equals(appointment.getStatus()) || STATUS_CANCELLED.equals(appointment.getStatus())) {
            throw new IllegalArgumentException("当前预约不可取消");
        }
        Slot slot = findSlot(appointment.getSlotId());
        slotRepository.updateStatus(slot.getId(), 0, slot.getVersion());
        appointment.setStatus(STATUS_CANCELLED);
        appointment.setCancelReason(cancelReason);
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentRepository.update(appointment);
        blacklistService.recordCancellation(patientId, appointmentId);
        return appointment;
    }

    @Override
    public List<Appointment> myAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    private Slot findAvailableSlot(Long slotId) {
        Slot slot = findSlot(slotId);
        if (slot.getStatus() != 0) {
            throw new IllegalArgumentException("号源不可用");
        }
        return slot;
    }

    private Slot findSlot(Long slotId) {
        return slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("号源不存在"));
    }

    private Appointment findOwnedAppointment(Long patientId, Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在或无权限操作"));
        if (!appointment.getPatientId().equals(patientId)) {
            throw new IllegalArgumentException("预约不存在或无权限操作");
        }
        return appointment;
    }

    private Long findDoctorIdBySlot(Long scheduleId) {
        return scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("排班不存在"))
                .getDoctorId();
    }
}
