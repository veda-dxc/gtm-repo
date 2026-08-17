package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String users(Model model) {
        model.addAttribute("users", userService.all());
        return "admin/users";
    }

    @PostMapping("/create")
    public String create(User user, RedirectAttributes ra) {
        try {
            userService.save(user);
            ra.addFlashAttribute("success", "User created successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long id,
                         @RequestParam String fullName,
                         @RequestParam String role,
                         @RequestParam(required = false) String newPassword,
                         RedirectAttributes ra) {
        try {
            User existing = userService.findById(id);
            existing.setFullName(fullName);
            existing.setRole(role);
            // Update password only if a new one is provided
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                existing.setPassword(passwordEncoder.encode(newPassword.trim()));
            }
            userService.update(existing);
            ra.addFlashAttribute("success", "User updated successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes ra) {
        try {
            userService.deleteById(id);
            ra.addFlashAttribute("success", "User deleted successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Unable to delete this user right now. Please unassign linked records and try again.");
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/processor-access")
    public String setProcessorAccess(@RequestParam Long id,
                                     @RequestParam boolean allowed,
                                     RedirectAttributes ra) {
        try {
            userService.setProcessorAccess(id, allowed);
            ra.addFlashAttribute("success", allowed
                    ? "Processor access granted."
                    : "Processor access revoked.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
