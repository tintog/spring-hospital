package com.example.springhospital.service;

import com.example.springhospital.model.BlacklistEntry;

import java.util.List;

public interface BlacklistService {

    boolean isBlacklisted(Long patientId);

    void recordCancellation(Long patientId, Long appointmentId);

    BlacklistEntry blacklist(Long patientId, String reason);

    void unblacklist(Long patientId);

    List<BlacklistEntry> list();
}
