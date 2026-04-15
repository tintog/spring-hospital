CREATE TABLE IF NOT EXISTS departments (
  id BIGINT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(255),
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  phone VARCHAR(30) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  real_name VARCHAR(100),
  id_card VARCHAR(50),
  status INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS doctors (
  id BIGINT PRIMARY KEY,
  user_id BIGINT,
  department_id BIGINT NOT NULL,
  title VARCHAR(100),
  specialty VARCHAR(255),
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS schedules (
  id BIGINT PRIMARY KEY,
  doctor_id BIGINT NOT NULL,
  work_date DATE NOT NULL,
  time_slot VARCHAR(20) NOT NULL,
  max_patients INT NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS slots (
  id BIGINT PRIMARY KEY,
  schedule_id BIGINT NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status INT NOT NULL,
  version BIGINT NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS appointments (
  id BIGINT PRIMARY KEY,
  patient_id BIGINT NOT NULL,
  slot_id BIGINT NOT NULL,
  doctor_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL,
  pay_amount DECIMAL(10,2) NOT NULL,
  cancel_reason VARCHAR(255),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS cancel_logs (
  id BIGINT PRIMARY KEY,
  patient_id BIGINT NOT NULL,
  appointment_id BIGINT NOT NULL,
  type VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS blacklists (
  id BIGINT PRIMARY KEY,
  patient_id BIGINT NOT NULL UNIQUE,
  reason VARCHAR(255),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);
