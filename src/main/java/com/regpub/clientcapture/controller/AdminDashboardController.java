
package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.enums.TaskStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.regpub.clientcapture.service.TaskService;

@Controller
public class AdminDashboardController {

    private final TaskService taskService;

    public AdminDashboardController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalTasks", taskService.count());
        model.addAttribute("assignedTasks", taskService.countByStatus(TaskStatus.ASSIGNED));
        model.addAttribute("inProgressTasks", taskService.countByStatus(TaskStatus.IN_PROGRESS));
        return "admin/dashboard";
    }
}
