package com.example.springhospital.service.impl;

import com.example.springhospital.model.BlacklistEntry;
import com.example.springhospital.model.CancelLog;
import com.example.springhospital.model.CancelLogType;
import com.example.springhospital.repository.BlacklistRepository;
import com.example.springhospital.repository.CancelLogRepository;
import com.example.springhospital.repository.InMemoryHospitalRepository;
import com.example.springhospital.service.BlacklistService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BlacklistServiceImpl implements BlacklistService {

    private static final Logger log = LoggerFactory.getLogger(BlacklistServiceImpl.class);

    private final BlacklistRepository blacklistRepository;
    private final CancelLogRepository cancelLogRepository;

    public BlacklistServiceImpl(BlacklistRepository blacklistRepository, CancelLogRepository cancelLogRepository) {
        this.blacklistRepository = blacklistRepository;
        this.cancelLogRepository = cancelLogRepository;
    }

    @Override
    public boolean isBlacklisted(Long patientId) {
        try {
            return blacklistRepository.findByPatientId(patientId)
                    .map(entry -> entry.getStatus() == null || entry.getStatus() == com.example.springhospital.model.BlacklistStatus.ACTIVE)
                    .orElse(false);
        } catch (Exception ex) {
            log.warn("[BLACKLIST] failed to check blacklist for patientId={}. Fallback to not blacklisted.", patientId, ex);
            return false;
        }
    }

    @Override
    public void recordCancellation(Long patientId, Long appointmentId) {
        long cancelCount = cancelLogRepository.findAll().stream()
                .filter(log -> log.getPatientId().equals(patientId))
                .filter(log -> log.getType() == CancelLogType.CANCEL)
                .count();
        if (cancelCount >= 3 && !isBlacklisted(patientId)) {
            blacklist(patientId, "取消次数过多");
        }
    }

    @Override
    public BlacklistEntry blacklist(Long patientId, String reason) {
        BlacklistEntry existing = blacklistRepository.findByPatientId(patientId).orElse(null);
        if (existing != null) {
            existing.setStatus(com.example.springhospital.model.BlacklistStatus.ACTIVE);
            existing.setReason(reason);
            existing.setUpdatedAt(LocalDateTime.now());
            blacklistRepository.update(existing);
            return existing;
        }
        BlacklistEntry entry = new BlacklistEntry();
        entry.setId(InMemoryHospitalRepository.nextId());
        entry.setPatientId(patientId);
        entry.setStatus(com.example.springhospital.model.BlacklistStatus.ACTIVE);
        entry.setReason(reason);
        entry.setCreatedAt(LocalDateTime.now());
        entry.setUpdatedAt(LocalDateTime.now());
        blacklistRepository.save(entry);
        return entry;
    }

    @Override
    public void unblacklist(Long patientId) {
        blacklistRepository.findByPatientId(patientId).ifPresent(entry -> {
            entry.setStatus(com.example.springhospital.model.BlacklistStatus.INACTIVE);
            entry.setUpdatedAt(LocalDateTime.now());
            blacklistRepository.update(entry);
            blacklistRepository.deleteByPatientId(patientId);
        });
    }

    @Override
    public List<BlacklistEntry> list() {
        return blacklistRepository.findAll();
    }
}
