package com.example.itksdata.repository;

import com.example.itksdata.model.Employee;
import com.example.itksdata.model.EmployeeProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<EmployeeProjection> findAllProjectedBy();

    EmployeeProjection findProjectedById(Long id);

    List<EmployeeProjection> findByDepartmentId(Long departmentId);
}