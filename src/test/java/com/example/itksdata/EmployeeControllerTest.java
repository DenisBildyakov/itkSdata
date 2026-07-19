package com.example.itksdata;

import com.example.itksdata.controller.EmployeeController;
import com.example.itksdata.model.Department;
import com.example.itksdata.model.Employee;
import com.example.itksdata.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeService employeeService;

    private final String baseUrl = "/api/employees";

    @Test
    void createEmployee_shouldReturnCreatedEmployee() throws Exception {
        Department department = new Department("IT");
        department.setId(1L);

        Employee employee = new Employee("John", "Doe", "Developer", 75000.0, department);
        employee.setId(1L);

        when(employeeService.createEmployee(any(Employee.class))).thenReturn(employee);

        mockMvc.perform(post(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.position").value("Developer"))
                .andExpect(jsonPath("$.salary").value(75000.0))
                .andExpect(jsonPath("$.department").doesNotExist()); // поле игнорируется при сериализации

        verify(employeeService).createEmployee(any(Employee.class));
    }

    @Test
    void getAllEmployees_shouldReturnListOfEmployees() throws Exception {
        Department department = new Department("HR");
        department.setId(1L);

        Employee emp1 = new Employee("Alice", "Smith", "Manager", 85000.0, department);
        emp1.setId(1L);
        Employee emp2 = new Employee("Bob", "Johnson", "Analyst", 65000.0, department);
        emp2.setId(2L);

        List<Employee> employees = Arrays.asList(emp1, emp2);

        when(employeeService.getAllEmployees()).thenReturn(employees);

        mockMvc.perform(get(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].firstName").value("Alice"))
                .andExpect(jsonPath("$[0].lastName").value("Smith"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].firstName").value("Bob"))
                .andExpect(jsonPath("$[1].lastName").value("Johnson"))
                .andExpect(jsonPath("$[0].department").doesNotExist());

        verify(employeeService).getAllEmployees();
    }

    @Test
    void getEmployeeById_shouldReturnEmployee() throws Exception {
        Long id = 1L;
        Department department = new Department("Finance");
        department.setId(2L);
        Employee employee = new Employee("Charlie", "Brown", "Accountant", 70000.0, department);
        employee.setId(id);

        when(employeeService.getEmployeeById(id)).thenReturn(employee);

        mockMvc.perform(get(baseUrl + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.firstName").value("Charlie"))
                .andExpect(jsonPath("$.lastName").value("Brown"))
                .andExpect(jsonPath("$.position").value("Accountant"))
                .andExpect(jsonPath("$.salary").value(70000.0))
                .andExpect(jsonPath("$.department").doesNotExist());

        verify(employeeService).getEmployeeById(id);
    }

    @Test
    void updateEmployee_shouldReturnUpdatedEmployee() throws Exception {
        Long id = 1L;
        Department department = new Department("Engineering");
        department.setId(3L);
        Employee updatedEmployee = new Employee("David", "Williams", "Senior Developer", 90000.0, department);
        updatedEmployee.setId(id);

        when(employeeService.updateEmployee(eq(id), any(Employee.class))).thenReturn(updatedEmployee);

        mockMvc.perform(put(baseUrl + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedEmployee)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.firstName").value("David"))
                .andExpect(jsonPath("$.lastName").value("Williams"))
                .andExpect(jsonPath("$.position").value("Senior Developer"))
                .andExpect(jsonPath("$.salary").value(90000.0))
                .andExpect(jsonPath("$.department").doesNotExist());

        verify(employeeService).updateEmployee(eq(id), any(Employee.class));
    }

    @Test
    void deleteEmployee_shouldReturnNoContent() throws Exception {
        Long id = 1L;
        doNothing().when(employeeService).deleteEmployee(id);

        mockMvc.perform(delete(baseUrl + "/{id}", id))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteEmployee(id);
    }
}