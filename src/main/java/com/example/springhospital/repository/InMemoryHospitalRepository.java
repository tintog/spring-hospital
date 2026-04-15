package com.example.springhospital.repository;

import com.example.springhospital.model.Appointment;
import com.example.springhospital.model.CancelLog;
import com.example.springhospital.model.Department;
import com.example.springhospital.model.Doctor;
import com.example.springhospital.model.Schedule;
import com.example.springhospital.model.Slot;
import com.example.springhospital.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

public final class InMemoryHospitalRepository {

    public static final AtomicLong ID_GENERATOR = new AtomicLong(2000);
    public static final Map<Long, User> USERS = new ConcurrentHashMap<>();
    public static final Map<Long, Department> DEPARTMENTS = new ConcurrentHashMap<>();
    public static final Map<Long, Doctor> DOCTORS = new ConcurrentHashMap<>();
    public static final Map<Long, Schedule> SCHEDULES = new ConcurrentHashMap<>();
    public static final Map<Long, Slot> SLOTS = new ConcurrentHashMap<>();
    public static final Map<Long, Appointment> APPOINTMENTS = new ConcurrentHashMap<>();
    public static final Map<Long, CancelLog> CANCEL_LOGS = new ConcurrentHashMap<>();
    public static final List<String> EVENTS = new CopyOnWriteArrayList<>();

    private InMemoryHospitalRepository() {
    }

    public static long nextId() {
        return ID_GENERATOR.incrementAndGet();
    }

    public static <T> List<T> toList(Map<Long, T> source) {
        return new ArrayList<>(source.values());
    }

    public static List<String> getEventsSnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(EVENTS));
    }
}
