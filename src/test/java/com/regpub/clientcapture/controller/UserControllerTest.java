package com.regpub.clientcapture.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    private User buildUser(String email, String fullName, String role) {
        User u = new User();
        u.setEmail(email);
        u.setFullName(fullName);
        u.setRole(role);
        u.setProcessorAccessEnabled(false);
        return u;
    }

    @Test
    @DisplayName("POST /api/users → creates user")
    void createUser() throws Exception {
        User input = new User();
        input.setEmail("new@test.com");
        input.setPassword("ValidPass1");
        input.setFullName("New User");
        input.setProcessorAccessEnabled(false);

        User saved = buildUser("new@test.com", "New User", "PROCESSOR");

        when(userService.save(any(User.class))).thenReturn(saved);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@test.com"))
                .andExpect(jsonPath("$.role").value("PROCESSOR"));
    }

    @Test
    @DisplayName("GET /api/users → returns all users")
    void getAllUsers() throws Exception {
        User u1 = buildUser("a@test.com", "User A", "ADMIN");
        User u2 = buildUser("b@test.com", "User B", "PROCESSOR");

        when(userService.all()).thenReturn(List.of(u1, u2));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("a@test.com"))
                .andExpect(jsonPath("$[1].email").value("b@test.com"));
    }

    @Test
    @DisplayName("POST /api/users → service is invoked")
    void createUser_verifyServiceCall() throws Exception {
        User input = new User();
        input.setEmail("test@x.com");
        input.setPassword("Abc12345");
        input.setProcessorAccessEnabled(false);

        User saved = buildUser("test@x.com", "Test", "PROCESSOR");

        when(userService.save(any(User.class))).thenReturn(saved);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk());

        verify(userService).save(any(User.class));
    }
}
