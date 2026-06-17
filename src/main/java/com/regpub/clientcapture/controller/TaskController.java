
package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.service.TaskService;
// imports trimmed
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
