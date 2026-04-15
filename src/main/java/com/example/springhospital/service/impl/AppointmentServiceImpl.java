package com.example.springhospital.service.impl;

import com.example.springhospital.dto.AppointmentDetailResponse;
import com.example.springhospital.dto.AppointmentRequest;
import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.AppointmentStatus;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Slot;
import com.example.springhospital.model.SlotStatus;
import com.example.springhospital.repository.AppointmentRepository;
import com.example.springhospital.repository.DepartmentRepository;
import com.example.springhospital.repository.DoctorRepository;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.repository.ScheduleRepository;
import com.example.springhospital.repository.SlotRepository;
import com.example.springhospital.repository.UserRepository;
import com.example.springhospital.service.AppointmentService;
import com.example.springhospital.service.BlacklistService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentServiceImpl.class);
    private static final AppointmentStatus STATUS_WAIT_PAY = AppointmentStatus.WAIT_PAY;
    private static final AppointmentStatus STATUS_WAIT_VISIT = AppointmentStatus.WAIT_VISIT;
    private static final AppointmentStatus STATUS_FINISHED = AppointmentStatus.COMPLETED;
    private static final AppointmentStatus STATUS_CANCELLED = AppointmentStatus.CANCELLED;

    private final AppointmentRepository appointmentRepository;
    private final SlotRepository slotRepository;
    private final ScheduleRepository scheduleRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final BlacklistService blacklistService;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository,
                                  SlotRepository slotRepository,
                                  ScheduleRepository scheduleRepository,
                                  DoctorRepository doctorRepository,
                                  DepartmentRepository departmentRepository,
                                  UserRepository userRepository,
                                  BlacklistService blacklistService) {
        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
        this.scheduleRepository = scheduleRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.blacklistService = blacklistService;
    }

    @Override
    @Transactional
    public Appointment create(Long patientId, AppointmentRequest request) {
        if (patientId == null) {
            throw new IllegalArgumentException("未登录患者不能预约");
        }
        if (request == null || request.getSlotId() == null) {
            throw new IllegalArgumentException("号源不能为空");
        }
        log.info("[APPOINTMENT_CREATE] patientId={}, requestSlotId={}, payAmount={}", patientId, request.getSlotId(), request.getPayAmount());
        Slot slot = findAvailableSlot(request.getSlotId());
        log.info("[APPOINTMENT_CREATE] found slot id={}, scheduleId={}, status={}, version={}, startTime={}, endTime={}",
                slot.getId(), slot.getScheduleId(), slot.getStatus(), slot.getVersion(), slot.getStartTime(), slot.getEndTime());
        if (blacklistService.isBlacklisted(patientId)) {
            log.warn("[APPOINTMENT_CREATE] patientId={} is blacklisted", patientId);
            throw new IllegalArgumentException("当前账户已被拉黑，无法预约");
        }

        boolean hasUnfinishedAppointment = appointmentRepository.findByPatientId(patientId).stream()
                .anyMatch(item -> item.getStatus() == STATUS_WAIT_PAY || item.getStatus() == STATUS_WAIT_VISIT);
        if (hasUnfinishedAppointment) {
            log.warn("[APPOINTMENT_CREATE] patientId={} already has unfinished appointment", patientId);
            throw new IllegalArgumentException("当前患者已有未完成预约，不能重复预约");
        }

        int locked = slotRepository.updateStatus(slot.getId(), SlotStatus.LOCKED, slot.getVersion());
        if (locked == 0) {
            throw new IllegalStateException("号源锁定失败");
        }
        log.info("[APPOINTMENT_CREATE] slot locked, slotId={}, newStatus=LOCKED", slot.getId());

        Appointment appointment = new Appointment();
        appointment.setId(appointmentRepository.nextId());
        appointment.setPatientId(patientId);
        appointment.setSlotId(slot.getId());
        Long doctorId = findDoctorIdBySlot(slot.getScheduleId());
        appointment.setDoctorId(doctorId);
        appointment.setStatus(STATUS_WAIT_PAY);
        appointment.setPayAmount(request.getPayAmount() == null ? new java.math.BigDecimal("20.00") : request.getPayAmount());
        appointment.setCreatedAt(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
        log.info("[APPOINTMENT_CREATE] saving appointment id={}, patientId={}, slotId={}, doctorId={}, status={}, payAmount={}",
                appointment.getId(), appointment.getPatientId(), appointment.getSlotId(), appointment.getDoctorId(), appointment.getStatus(), appointment.getPayAmount());
        appointmentRepository.save(appointment);
        log.info("[APPOINTMENT_CREATE] appointment saved successfully, appointmentId={}", appointment.getId());
        return appointment;
    }

    @Override
    @Transactional
    public Appointment pay(Long patientId, Long appointmentId) {
        Appointment appointment = findOwnedAppointment(patientId, appointmentId);
        if (appointment.getStatus() != STATUS_WAIT_PAY) {
            throw new IllegalArgumentException("当前预约不可支付");
        }
        Slot slot = findSlot(appointment.getSlotId());
        int booked = slotRepository.updateStatus(slot.getId(), SlotStatus.BOOKED, slot.getVersion());
        if (booked == 0) {
            throw new IllegalStateException("号源更新失败，支付未完成");
        }
        appointment.setStatus(STATUS_WAIT_VISIT);
        appointment.setUpdatedAt(LocalDateTime.now());
        int updated = appointmentRepository.update(appointment);
        if (updated == 0) {
            throw new IllegalStateException("预约支付状态更新失败");
        }
        return appointment;
    }

    @Override
    @Transactional
    public Appointment cancel(Long patientId, Long appointmentId, String cancelReason) {
        Appointment appointment = findOwnedAppointment(patientId, appointmentId);
        if (appointment.getStatus() == STATUS_FINISHED || appointment.getStatus() == STATUS_CANCELLED) {
            throw new IllegalArgumentException("当前预约不可取消");
        }
        Slot slot = findSlot(appointment.getSlotId());
        int available = slotRepository.updateStatus(slot.getId(), SlotStatus.AVAILABLE, slot.getVersion());
        if (available == 0) {
            throw new IllegalStateException("号源回退失败，取消未完成");
        }
        appointment.setStatus(STATUS_CANCELLED);
        appointment.setCancelReason(cancelReason);
        appointment.setUpdatedAt(LocalDateTime.now());
        int updated = appointmentRepository.update(appointment);
        if (updated == 0) {
            throw new IllegalStateException("预约取消状态更新失败");
        }
        blacklistService.recordCancellation(patientId, appointmentId);
        return appointment;
    }

    @Override
    public List<AppointmentDetailResponse> myAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream().map(this::toDetailResponse).toList();
    }

    private AppointmentDetailResponse toDetailResponse(Appointment appointment) {
        AppointmentDetailResponse response = new AppointmentDetailResponse();
        response.setId(appointment.getId());
        response.setPatientId(appointment.getPatientId());
        response.setSlotId(appointment.getSlotId());
        response.setDoctorId(appointment.getDoctorId());
        response.setStatus(appointment.getStatus() == null ? null : appointment.getStatus().getCode());
        response.setStatusLabel(appointment.getStatus() == null ? null : appointment.getStatus().getLabel());
        response.setPayAmount(appointment.getPayAmount());
        response.setCancelReason(appointment.getCancelReason());
        response.setCreatedAt(appointment.getCreatedAt());
        response.setUpdatedAt(appointment.getUpdatedAt());

        doctorRepository.findById(appointment.getDoctorId()).ifPresent(doctor -> {
            AppointmentDetailResponse.DoctorSummary doctorSummary = new AppointmentDetailResponse.DoctorSummary();
            doctorSummary.setId(doctor.getId());
            doctorSummary.setUserId(doctor.getUserId());
            doctorSummary.setDepartmentId(doctor.getDepartmentId());
            doctorSummary.setTitle(doctor.getTitle());
            doctorSummary.setSpecialty(doctor.getSpecialty());
            userRepository.findById(doctor.getUserId()).ifPresent(user -> {
                doctorSummary.setUsername(user.getUsername());
                doctorSummary.setRealName(user.getRealName());
            });
            departmentRepository.findById(doctor.getDepartmentId()).ifPresent(department -> doctorSummary.setDepartmentName(department.getName()));
            response.setDoctor(doctorSummary);
        });

        return response;
    }

    private Slot findAvailableSlot(Long slotId) {
        Slot slot = findSlot(slotId);
        log.info("[APPOINTMENT_CREATE] validating slot id={}, status={}, version={}", slot.getId(), slot.getStatus(), slot.getVersion());
        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            log.warn("[APPOINTMENT_CREATE] slot not available, slotId={}, status={}", slot.getId(), slot.getStatus());
            throw new IllegalArgumentException("号源不可用");
        }
        return slot;
    }

    private Slot findSlot(Long slotId) {
        log.info("[APPOINTMENT_CREATE] loading slot by id={}", slotId);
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
        log.info("[APPOINTMENT_CREATE] resolving doctor by scheduleId={}", scheduleId);
        Long doctorId = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("排班不存在"))
                .getDoctorId();
        log.info("[APPOINTMENT_CREATE] resolved doctorId={} from scheduleId={}", doctorId, scheduleId);
        return doctorId;
    }
}
