package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.service.PasswordResetService;
import com.regpub.clientcapture.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthViewControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @Mock
    private PasswordResetService passwordResetService;

    @InjectMocks
    private AuthViewController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /login → returns login view")
    void loginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    @DisplayName("GET /register → returns register view")
    void registerPage() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
    }

    @Test
    @DisplayName("GET /forgot-password → returns forgot password view")
    void forgotPasswordPage() throws Exception {
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"));
    }

    @Test
    @DisplayName("POST /forgot-password → sends reset link and shows success")
    void forgotPasswordSubmit() throws Exception {
        mockMvc.perform(post("/forgot-password").param("email", "user@test.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attributeExists("success"));

        verify(passwordResetService).sendResetLinkIfUserExists(eq("user@test.com"), anyString());
    }

    @Test
    @DisplayName("GET /reset-password → valid token shows reset form")
    void resetPasswordPage_validToken() throws Exception {
        when(passwordResetService.isValidToken("u@t.com", "tok123")).thenReturn(true);

        mockMvc.perform(get("/reset-password")
                        .param("email", "u@t.com")
                        .param("token", "tok123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attribute("email", "u@t.com"))
                .andExpect(model().attribute("token", "tok123"));
    }

    @Test
    @DisplayName("GET /reset-password → invalid token shows error")
    void resetPasswordPage_invalidToken() throws Exception {
        when(passwordResetService.isValidToken("u@t.com", "bad")).thenReturn(false);

        mockMvc.perform(get("/reset-password")
                        .param("email", "u@t.com")
                        .param("token", "bad"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    @DisplayName("POST /reset-password → passwords don't match shows error")
    void resetPasswordSubmit_mismatch() throws Exception {
        mockMvc.perform(post("/reset-password")
                        .param("email", "u@t.com")
                        .param("token", "tok")
                        .param("password", "Pass1234")
                        .param("confirmPassword", "Different1"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    @DisplayName("POST /reset-password → success redirects to login")
    void resetPasswordSubmit_success() throws Exception {
        mockMvc.perform(post("/reset-password")
                        .param("email", "u@t.com")
                        .param("token", "tok")
                        .param("password", "NewPass1")
                        .param("confirmPassword", "NewPass1"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("success"));

        verify(passwordResetService).resetPassword("u@t.com", "tok", "NewPass1");
    }

    @Test
    @DisplayName("POST /reset-password → exception shows error")
    void resetPasswordSubmit_exception() throws Exception {
        doThrow(new RuntimeException("Token expired"))
                .when(passwordResetService).resetPassword(anyString(), anyString(), anyString());

        mockMvc.perform(post("/reset-password")
                        .param("email", "u@t.com")
                        .param("token", "tok")
                        .param("password", "NewPass1")
                        .param("confirmPassword", "NewPass1"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    @DisplayName("POST /register → success shows login")
    void registerSubmit_success() throws Exception {
        when(userService.save(any(User.class))).thenReturn(new User());

        mockMvc.perform(post("/register")
                        .param("fullName", "Test User")
                        .param("email", "new@test.com")
                        .param("password", "Pass1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("success"));
    }

    @Test
    @DisplayName("POST /register → failure shows register with error")
    void registerSubmit_failure() throws Exception {
        when(userService.save(any(User.class))).thenThrow(new RuntimeException("Email exists"));

        mockMvc.perform(post("/register")
                        .param("fullName", "Test User")
                        .param("email", "dup@test.com")
                        .param("password", "Pass1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    @DisplayName("GET /home → admin redirects to /reports")
    void home_admin() throws Exception {
        Authentication auth = mock(Authentication.class);
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))).when(auth).getAuthorities();

        mockMvc.perform(get("/home").principal(auth))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/reports"));
    }

    @Test
    @DisplayName("GET /home → processor redirects to /tasks/my")
    void home_processor() throws Exception {
        Authentication auth = mock(Authentication.class);
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_PROCESSOR"))).when(auth).getAuthorities();

        mockMvc.perform(get("/home").principal(auth))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks/my"));
    }

    @Test
    @DisplayName("GET /access-denied → returns access denied view")
    void accessDenied() throws Exception {
        mockMvc.perform(get("/access-denied"))
                .andExpect(status().isOk())
                .andExpect(view().name("error/access-denied"));
    }
}
