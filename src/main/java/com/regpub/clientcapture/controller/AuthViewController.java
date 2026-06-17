
package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.service.PasswordResetService;
import com.regpub.clientcapture.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthViewController {

    private final UserService userService;
    private final PasswordResetService passwordResetService;

    public AuthViewController(UserService userService, PasswordResetService passwordResetService) {
        this.userService = userService;
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPasswordSubmit(@RequestParam String email,
                                       HttpServletRequest request,
                                       Model model) {
        String baseUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        passwordResetService.sendResetLinkIfUserExists(email, baseUrl);
        model.addAttribute("success", "If the email address is registered, a password reset link has been sent to your inbox. Check your email and spam folder.");
        return "auth/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam String email,
                                    @RequestParam String token,
                                    Model model) {
        if (!passwordResetService.isValidToken(email, token)) {
            model.addAttribute("error", "Invalid or expired verification link.");
            return "auth/forgot-password";
        }

        model.addAttribute("email", email);
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPasswordSubmit(@RequestParam String email,
                                      @RequestParam String token,
                                      @RequestParam String password,
                                      @RequestParam String confirmPassword,
                                      Model model) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("email", email);
            model.addAttribute("token", token);
            return "auth/reset-password";
        }

        try {
            passwordResetService.resetPassword(email, token, password);
            model.addAttribute("success", "Password reset successful. You can now login.");
            return "auth/login";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("email", email);
            model.addAttribute("token", token);
            return "auth/reset-password";
        }
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam String fullName,
                                 @RequestParam String email,
                                 @RequestParam String password,
                                 Model model) {
        try {
            User u = new User();
            u.setFullName(fullName);
            u.setEmail(email);
            u.setPassword(password);
            u.setRole("PROCESSOR");
            userService.save(u);
            model.addAttribute("success", "Registration successful. You can now login.");
            return "auth/login";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/home")
    public String home(Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isLead = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_LEAD"));

        boolean isProcessor = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PROCESSOR"));

        if (isAdmin || isLead) {
            return "redirect:/reports";
        }

        if (isProcessor) {
            return "redirect:/tasks/my";
        }

        return "redirect:/login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
