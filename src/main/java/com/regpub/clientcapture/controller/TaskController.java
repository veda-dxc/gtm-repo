
package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.service.TaskService;
// imports trimmed
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService s;

    public TaskController(TaskService s) {
        this.s = s;
    }

    @PostMapping
    public Task create(@RequestBody Task t) {
        return s.create(t);
    }

    @PostMapping("/assign")
    public Task assign(@RequestParam Long taskId, @RequestParam Long userId) {
        return s.assign(taskId, userId);
    }

    @PostMapping("/start")
    public Task start(@RequestParam Long taskId, @RequestParam Long userId) {
        return s.start(taskId, userId);
    }

    @PostMapping("/complete")
    public Task complete(@RequestParam Long taskId) {
        return s.complete(taskId);
    }

    @PostMapping("/reopen")
    public ResponseEntity<?> reopen(@RequestParam Long taskId, Authentication authentication) {
        if (authentication == null || authentication.getAuthorities().stream()
                .noneMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", false);
            resp.put("message", "Not authorized");
            return ResponseEntity.status(403).body(resp);
        }
        try {
            s.reopen(taskId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Task reopened successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to reopen task");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping
    public List<Task> all() {
        return s.getAll();
    }


//    @GetMapping("/my")
//    public String myTasks(Model model, Authentication auth) {
//
//        String username = auth.getName();
//
//        model.addAttribute("tasks", s.findByAssignedUser(username));
//
//        return "tasks/my";
//    }

}
