package com.example.springhospital.repository;

import com.example.springhospital.model.Department;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class DepartmentRepository {

    private final JdbcTemplate jdbcTemplate;

    public DepartmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Department> findAll() {
        return jdbcTemplate.query("SELECT id, name, description, created_at FROM departments ORDER BY id", departmentRowMapper());
    }

    public Optional<Department> findById(Long id) {
        List<Department> departments = jdbcTemplate.query("SELECT id, name, description, created_at FROM departments WHERE id = ?", departmentRowMapper(), id);
        return departments.stream().findFirst();
    }

    public Department save(Department department) {
        jdbcTemplate.update(
                "INSERT INTO departments (id, name, description, created_at) VALUES (?, ?, ?, ?)",
                department.getId(), department.getName(), department.getDescription(), Timestamp.valueOf(department.getCreatedAt())
        );
        return department;
    }

    public int update(Department department) {
        return jdbcTemplate.update(
                "UPDATE departments SET name = ?, description = ? WHERE id = ?",
                department.getName(), department.getDescription(), department.getId()
        );
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM departments WHERE id = ?", id);
    }

    private RowMapper<Department> departmentRowMapper() {
        return (ResultSet rs, int rowNum) -> {
            Department department = new Department();
            department.setId(rs.getLong("id"));
            department.setName(rs.getString("name"));
            department.setDescription(rs.getString("description"));
            Timestamp timestamp = rs.getTimestamp("created_at");
            department.setCreatedAt(timestamp == null ? LocalDateTime.now() : timestamp.toLocalDateTime());
            return department;
        };
    }
}
