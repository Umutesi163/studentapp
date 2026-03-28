package com.example.studentapp.controller;

import com.example.studentapp.dto.StudentDTO;
import com.example.studentapp.security.JwtAuthenticationFilter;
import com.example.studentapp.security.JwtUtil;
import com.example.studentapp.security.OAuth2SuccessHandler;
import com.example.studentapp.security.UserDetailsServiceImpl;
import com.example.studentapp.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
@Import({JwtAuthenticationFilter.class, JwtUtil.class})
class StudentControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean StudentService studentService;
    @MockitoBean UserDetailsServiceImpl userDetailsService;
    @MockitoBean OAuth2SuccessHandler oauth2SuccessHandler;

    @Test
    void getStudents_noAuth_returns200() throws Exception {
        when(studentService.findAll()).thenReturn(List.of(
                new StudentDTO(1L, "Alice", "alice@example.com", "Computer Science")
        ));
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alice"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void deleteStudent_withStudentRole_returns403() throws Exception {
        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteStudent_withAdminRole_returns204() throws Exception {
        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void getStudentById_authenticated_returns200() throws Exception {
        when(studentService.findById(1L))
                .thenReturn(new StudentDTO(1L, "Alice", "alice@example.com", "Computer Science"));
        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }
}
