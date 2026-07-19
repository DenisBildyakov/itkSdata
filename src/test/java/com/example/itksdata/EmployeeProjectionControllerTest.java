package com.example.itksdata;

import com.example.itksdata.controller.EmployeeProjectionController;
import com.example.itksdata.model.EmployeeProjection;
import com.example.itksdata.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeProjectionController.class)
class EmployeeProjectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeService employeeService;

    private final String baseUrl = "/api/employee-projections";

    record TestEmployeeProjection(String fullName, String position,
                                  String departmentName) implements EmployeeProjection {
    }

    @Test
    void getAllProjections_shouldReturnList() throws Exception {
        List<EmployeeProjection> projections = List.of(
                new TestEmployeeProjection("Alice Smith", "Manager", "HR"),
                new TestEmployeeProjection("Bob Johnson", "Analyst", "Finance")
        );

        when(employeeService.getAllEmployeeProjections()).thenReturn(projections);

        mockMvc.perform(get(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fullName").value("Alice Smith"))
                .andExpect(jsonPath("$[0].position").value("Manager"))
                .andExpect(jsonPath("$[0].departmentName").value("HR"))
                .andExpect(jsonPath("$[1].fullName").value("Bob Johnson"))
                .andExpect(jsonPath("$[1].position").value("Analyst"))
                .andExpect(jsonPath("$[1].departmentName").value("Finance"));

        verify(employeeService).getAllEmployeeProjections();
    }

    @Test
    void getProjectionById_shouldReturnProjection() throws Exception {
        Long id = 1L;
        EmployeeProjection projection = new TestEmployeeProjection("Charlie Brown", "Accountant", "IT");

        when(employeeService.getEmployeeProjection(id)).thenReturn(projection);

        mockMvc.perform(get(baseUrl + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Charlie Brown"))
                .andExpect(jsonPath("$.position").value("Accountant"))
                .andExpect(jsonPath("$.departmentName").value("IT"));

        verify(employeeService).getEmployeeProjection(id);
    }

    @Test
    void getProjectionsByDepartment_shouldReturnList() throws Exception {
        Long departmentId = 2L;
        List<EmployeeProjection> projections = List.of(
                new TestEmployeeProjection("David Williams", "Developer", "Engineering"),
                new TestEmployeeProjection("Eva Green", "Tester", "Engineering")
        );

        when(employeeService.getEmployeeProjectionsByDepartment(departmentId)).thenReturn(projections);

        mockMvc.perform(get(baseUrl + "/department/{departmentId}", departmentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fullName").value("David Williams"))
                .andExpect(jsonPath("$[0].position").value("Developer"))
                .andExpect(jsonPath("$[0].departmentName").value("Engineering"))
                .andExpect(jsonPath("$[1].fullName").value("Eva Green"))
                .andExpect(jsonPath("$[1].position").value("Tester"))
                .andExpect(jsonPath("$[1].departmentName").value("Engineering"));

        verify(employeeService).getEmployeeProjectionsByDepartment(departmentId);
    }
}