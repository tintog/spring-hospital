package com.example.springhospital.controller;

import com.example.springhospital.common.ApiResponse;
import com.example.springhospital.dto.DepartmentRequest;
import com.example.springhospital.model.Department;
import com.example.springhospital.service.DepartmentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/departments")
public class AdminDepartmentController {

    private final DepartmentService departmentService;

    public AdminDepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ApiResponse<List<Department>> list() {
        return ApiResponse.success(departmentService.list());
    }

    @PostMapping
    public ApiResponse<Department> create(@RequestBody DepartmentRequest request) {
        return ApiResponse.success("创建成功", departmentService.create(request));
    }

    @PutMapping("/{departmentId}")
    public ApiResponse<Department> update(@PathVariable Long departmentId, @RequestBody DepartmentRequest request) {
        return ApiResponse.success("更新成功", departmentService.update(departmentId, request));
    }

    @DeleteMapping("/{departmentId}")
    public ApiResponse<String> delete(@PathVariable Long departmentId) {
        departmentService.delete(departmentId);
        return ApiResponse.success("删除成功", "ok");
    }
}
