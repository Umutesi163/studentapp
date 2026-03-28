package com.example.studentapp.controller;

import com.example.studentapp.dto.AuthRequest;
import com.example.studentapp.dto.UserDTO;
import com.example.studentapp.model.User;
import com.example.studentapp.security.JwtAuthenticationFilter;
import com.example.studentapp.security.JwtUtil;
import com.example.studentapp.security.OAuth2SuccessHandler;
import com.example.studentapp.security.UserDetailsServiceImpl;
import com.example.studentapp.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {UserController.class, AuthController.class})
@Import({JwtAuthenticationFilter.class, JwtUtil.class})
class UserControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockitoBean UserService userService;
    @MockitoBean UserDetailsServiceImpl userDetailsService;
    @MockitoBean AuthenticationManager authenticationManager;
    @MockitoBean OAuth2SuccessHandler oauth2SuccessHandler;

    @Test
    void getUsers_noAuth_returns200() throws Exception {
        when(userService.findAll()).thenReturn(List.of(
                new UserDTO(1L, "alice", "alice@example.com", Set.of("ROLE_STUDENT"))
        ));
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteUser_withUserRole_returns403() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_withAdminRole_returns204() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void login_validCredentials_returnsJwt() throws Exception {
        User mockUser = User.builder()
                .id(1L)
                .username("alice")
                .email("alice@example.com")
                .password("encoded")
                .roles(Set.of("ROLE_STUDENT"))
                .build();

        when(authenticationManager.authenticate(any()))
                .thenReturn(new UsernamePasswordAuthenticationToken(
                        mockUser, null, mockUser.getAuthorities()));

        AuthRequest request = new AuthRequest();
        request.setUsername("alice");
        request.setPassword("alice123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("alice"));
    }
}
