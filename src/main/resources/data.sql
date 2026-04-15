INSERT INTO departments (id, name, description, created_at)
SELECT 1001, '内科', '常见内科疾病诊疗', NOW()
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE id = 1001);

INSERT INTO users (id, username, phone, password, role, real_name, id_card, status, created_at)
SELECT 2001, 'admin', '18800000000', '123456', 'ADMIN', '系统管理员', NULL, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE id = 2001);

INSERT INTO users (id, username, phone, password, role, real_name, id_card, status, created_at)
SELECT 2002, 'doctor1', '18800000001', '123456', 'DOCTOR', '张医生', NULL, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE id = 2002);

INSERT INTO doctors (id, user_id, department_id, title, specialty, created_at)
SELECT 2002, 2002, 1001, '主任医师', '呼吸系统疾病', NOW()
WHERE NOT EXISTS (SELECT 1 FROM doctors WHERE id = 2002);

INSERT INTO schedules (id, doctor_id, work_date, time_slot, max_patients, created_at)
SELECT 3001, 2002, CURRENT_DATE, 'AM', 20, NOW()
WHERE NOT EXISTS (SELECT 1 FROM schedules WHERE id = 3001);

INSERT INTO slots (id, schedule_id, start_time, end_time, status, version, created_at)
SELECT 4001, 3001, NOW(), DATE_ADD(NOW(), INTERVAL 30 MINUTE), 0, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM slots WHERE id = 4001);
