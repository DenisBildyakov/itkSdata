package com.example.itksdata.service;

import com.example.itksdata.model.Department;
import com.example.itksdata.model.Employee;
import com.example.itksdata.model.EmployeeProjection;
import com.example.itksdata.repository.DepartmentRepository;
import com.example.itksdata.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    // CRUD

    public Employee createEmployee(Employee employee) {
        Long departmentId = employee.getDepartment().getId();
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found with id: " + departmentId));
        employee.setDepartment(department);
        log.info("Создан сотрудник: {} {}", employee.getFirstName(), employee.getLastName());
        return employeeRepository.save(employee);
    }

    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee updateEmployee(Long id, Employee employeeDetails) {
        Employee existing = getEmployeeById(id);
        existing.setFirstName(employeeDetails.getFirstName());
        existing.setLastName(employeeDetails.getLastName());
        existing.setPosition(employeeDetails.getPosition());
        existing.setSalary(employeeDetails.getSalary());

        if (employeeDetails.getDepartment() != null) {
            Long deptId = employeeDetails.getDepartment().getId();
            Department department = departmentRepository.findById(deptId)
                    .orElseThrow(() -> new RuntimeException("Department not found with id: " + deptId));
            existing.setDepartment(department);
        }
        log.info("Обновлён сотрудник с id: {}", id);
        return employeeRepository.save(existing);
    }

    public void deleteEmployee(Long id) {
        Employee employee = getEmployeeById(id);
        employeeRepository.delete(employee);
        log.info("Удалён сотрудник с id: {}", id);
    }

    // Проекции

    @Transactional(readOnly = true)
    public EmployeeProjection getEmployeeProjection(Long id) {
        EmployeeProjection projection = employeeRepository.findProjectedById(id);
        if (projection == null) {
            throw new RuntimeException("Employee not found with id: " + id);
        }
        return projection;
    }

    @Transactional(readOnly = true)
    public List<EmployeeProjection> getAllEmployeeProjections() {
        return employeeRepository.findAllProjectedBy();
    }

    @Transactional(readOnly = true)
    public List<EmployeeProjection> getEmployeeProjectionsByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId);
    }
}
