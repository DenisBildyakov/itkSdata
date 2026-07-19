package com.example.itksdata.controller;

import com.example.itksdata.model.EmployeeProjection;
import com.example.itksdata.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
// TODO: сделать нормальное имя
@RequestMapping("/api/employee-projections")
@RequiredArgsConstructor
public class EmployeeProjectionController {

    private final EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<List<EmployeeProjection>> getAllProjections() {
        return ResponseEntity.ok(employeeService.getAllEmployeeProjections());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeProjection> getProjectionById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeProjection(id));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<EmployeeProjection>> getProjectionsByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(employeeService.getEmployeeProjectionsByDepartment(departmentId));
    }
}