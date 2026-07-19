package com.example.itksdata.model;

import org.springframework.beans.factory.annotation.Value;

public interface EmployeeProjection {

    @Value("#{target.firstName + ' ' + target.lastName}")
    String fullName();

    String position();

    @Value("#{target.department.name}")
    String departmentName();
}