package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.service.TaskService;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import com.regpub.clientcapture.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import com.regpub.clientcapture.service.ResearchEntryService;
import com.regpub.clientcapture.repository.EmailLogRepository;
import com.regpub.clientcapture.entity.EmailLog;
import com.regpub.clientcapture.entity.ResearchEntry;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/tasks")
public class ProcessorTaskController {

    private final TaskService taskService;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ResearchEntryService researchEntryService;
    private final EmailLogRepository emailLogRepository;

    public ProcessorTaskController(TaskService taskService,
                                   TaskRepository taskRepository,
                                   UserRepository userRepository,
                                   ResearchEntryService researchEntryService,
                                   EmailLogRepository emailLogRepository) {
        this.taskService = taskService;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.researchEntryService = researchEntryService;
        this.emailLogRepository = emailLogRepository;
    }

    @GetMapping("/my")
    public String myTasks(Authentication authentication, Model model) {
        String currentEmail = authentication != null ? authentication.getName() : null;
        User currentUser = currentEmail != null
                ? userRepository.findByEmailIgnoreCase(currentEmail).orElse(null)
                : null;

        List<Task> myTasks = currentEmail != null
                ? taskService.findByAssignedUserEmail(currentEmail)
                : java.util.Collections.emptyList();

        List<Task> otherTasks = currentEmail != null
                ? taskService.findAllActive().stream()
                .filter(t -> t.getAssignedTo() == null
                        || !t.getAssignedTo().getEmail().equalsIgnoreCase(currentEmail))
                .toList()
                : taskService.findAllActive();

        model.addAttribute("tasks", myTasks);
        model.addAttribute("otherTasks", otherTasks);
        model.addAttribute("currentUser", currentUser);
        return "tasks/my";
    }

    @GetMapping("/email-info")
    public String emailInfo(@RequestParam(required = false) Long processorId, Authentication authentication, Model model) {
        List<User> processors = userRepository.findByRoleIgnoreCase("PROCESSOR");
        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> "ROLE_PROCESSOR".equals(a.getAuthority()))) {
            String currentEmail = authentication.getName();
            processors = processors.stream().filter(p -> !p.getEmail().equalsIgnoreCase(currentEmail)).toList();
        }
        model.addAttribute("processors", processors);
        if (processorId != null) {
            List<EmailLog> logs = emailLogRepository.findByFromUser_IdOrderBySentAtDesc(processorId);
            model.addAttribute("logs", logs);
            model.addAttribute("selectedProcessorId", processorId);
            userRepository.findById(processorId).ifPresent(p -> model.addAttribute("selectedProcessor", p));
        }
        return "tasks/email-info";
    }

    @GetMapping("/entries")
    public String viewAllEntries(Model model) {
        List<ResearchEntry> entries = researchEntryService.findAllOrderByCreatedAtDesc();
        model.addAttribute("entries", entries);
        return "tasks/entries";
    }

    @GetMapping("/start")
    public String startTask(@RequestParam Long taskId, Authentication authentication, Model model) {
        String email = authentication.getName();
        User u = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        Task task = taskRepository.findById(taskId).orElseThrow();

        boolean isProcessor = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_PROCESSOR".equals(a.getAuthority()));
        boolean editable = isProcessor
                && task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(u.getId());

        if (editable) {
            taskService.start(taskId, u.getId());
        }

        model.addAttribute("task", task);
        model.addAttribute("taskId", taskId);
        model.addAttribute("editable", editable);
        boolean isAdmin = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("taskCompleted", task.getStatus() == com.regpub.clientcapture.enums.TaskStatus.FINISHED);
        // load latest research entry (if any) to pre-fill the form
        try {
            java.util.List<ResearchEntry> entries = researchEntryService.findByTaskId(taskId);
            if (entries != null && !entries.isEmpty()) {
                ResearchEntry last = entries.get(entries.size() - 1);
                model.addAttribute("lastEntry", last);
            }
        } catch (Exception ex) {
            // ignore, form will be empty
        }
        return "tasks/start";
    }

    @GetMapping("/complete")
    public String completeTask(@RequestParam Long taskId, Authentication authentication) {
        // Instead of directly marking the task finished from the dashboard,
        // send the user back to the form page so they can finish the remaining
        // fields and press the in-form Complete button.
        return "redirect:/tasks/start?taskId=" + taskId;
    }

    @PostMapping("/api/tasks/complete")
    public ResponseEntity<?> completeTaskApi(@RequestParam Long taskId, Authentication authentication) {
        try {
            List<ResearchEntry> entries = researchEntryService.findByTaskId(taskId);
            if (entries == null || entries.isEmpty()) {
                Map<String, Object> validationResponse = new HashMap<>();
                validationResponse.put("success", false);
                validationResponse.put("message", "Add at least one entry in the Entry List before completing this task");
                return ResponseEntity.badRequest().body(validationResponse);
            }
            // mark task as completed
            taskService.complete(taskId);
            // return success response without redirecting - client stays on form page
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Task completed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage() != null ? e.getMessage() : "Failed to complete task");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

}
