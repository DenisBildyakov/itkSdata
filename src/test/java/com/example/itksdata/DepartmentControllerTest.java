package com.example.itksdata;

import com.example.itksdata.controller.DepartmentController;
import com.example.itksdata.model.Department;
import com.example.itksdata.service.DepartmentService;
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

@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DepartmentService departmentService;

    private final String baseUrl = "/api/departments";

    @Test
    void createDepartment_shouldReturnCreatedDepartment() throws Exception {
        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        when(departmentService.createDepartment(any(Department.class))).thenReturn(department);

        mockMvc.perform(post(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(department)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("IT"));

        verify(departmentService).createDepartment(any(Department.class));
    }

    @Test
    void getAllDepartments_shouldReturnListOfDepartments() throws Exception {
        Department dept1 = new Department("HR");
        dept1.setId(1L);
        Department dept2 = new Department("Finance");
        dept2.setId(2L);
        List<Department> departments = Arrays.asList(dept1, dept2);

        when(departmentService.getAllDepartments()).thenReturn(departments);

        mockMvc.perform(get(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("HR"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].name").value("Finance"));

        verify(departmentService).getAllDepartments();
    }

    @Test
    void getDepartmentById_shouldReturnDepartment() throws Exception {
        Long id = 1L;
        Department department = new Department("IT");
        department.setId(id);

        when(departmentService.getDepartmentById(id)).thenReturn(department);

        mockMvc.perform(get(baseUrl + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("IT"));

        verify(departmentService).getDepartmentById(id);
    }

    @Test
    void updateDepartment_shouldReturnUpdatedDepartment() throws Exception {
        Long id = 1L;
        Department updatedDepartment = new Department("Engineering");
        updatedDepartment.setId(id);

        when(departmentService.updateDepartment(eq(id), any(Department.class))).thenReturn(updatedDepartment);

        mockMvc.perform(put(baseUrl + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDepartment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Engineering"));

        verify(departmentService).updateDepartment(eq(id), any(Department.class));
    }

    @Test
    void deleteDepartment_shouldReturnNoContent() throws Exception {
        Long id = 1L;
        doNothing().when(departmentService).deleteDepartment(id);

        mockMvc.perform(delete(baseUrl + "/{id}", id))
                .andExpect(status().isNoContent());

        verify(departmentService).deleteDepartment(id);
    }
}