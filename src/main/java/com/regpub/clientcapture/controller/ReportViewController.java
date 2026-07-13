package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.dto.report.ReportResponse;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.service.ReportService;
import com.regpub.clientcapture.service.TaskService;
import com.regpub.clientcapture.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reports")
public class ReportViewController {

    private final ReportService reportService;
    private final TaskService taskService;
    private final UserService userService;
    private final com.regpub.clientcapture.service.ResearchEntryService researchEntryService;

    public ReportViewController(ReportService reportService,
                                TaskService taskService,
                                UserService userService,
                                com.regpub.clientcapture.service.ResearchEntryService researchEntryService) {
        this.reportService = reportService;
        this.taskService = taskService;
        this.userService = userService;
        this.researchEntryService = researchEntryService;
    }

    @GetMapping("/processor-entries")
    public String processorEntriesPage() {
        return "report/processor-entries";
    }

    @GetMapping
    public String reportPage(
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String client,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) Long processorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model,
            Principal principal) {

        Page<ReportResponse> reportsPage;

        if (processorId != null) {
            reportsPage = reportService.getByProcessor(processorId, page, size);
        } else if (country != null && !country.isEmpty()) {
            reportsPage = reportService.getByCountry(country, page, size);
        } else if (condition != null && !condition.isEmpty()) {
            reportsPage = reportService.getByCondition(condition, page, size);
        } else {
            reportsPage = reportService.getAllSubmissions(page, size);
        }

        List<Task> everyTask = taskService.getAll();
        List<Task> activeAll = everyTask.stream()
                .filter(t -> t.getStatus() != com.regpub.clientcapture.enums.TaskStatus.FINISHED)
                .collect(Collectors.toList());
        List<Task> completedAll = everyTask.stream()
                .filter(t -> t.getStatus() == com.regpub.clientcapture.enums.TaskStatus.FINISHED)
                .collect(Collectors.toList());

        List<Task> filteredTasks = activeAll;
        List<Task> completedTasks = completedAll;
        if (processorId != null) {
            filteredTasks = activeAll.stream()
                    .filter(t -> t.getAssignedTo() != null && processorId.equals(t.getAssignedTo().getId()))
                    .collect(Collectors.toList());
            completedTasks = completedAll.stream()
                    .filter(t -> t.getAssignedTo() != null && processorId.equals(t.getAssignedTo().getId()))
                    .collect(Collectors.toList());
        }

        List<User> processors = userService.all().stream()
                .filter(u -> u.getRole() != null && "PROCESSOR".equalsIgnoreCase(u.getRole()))
                .collect(Collectors.toList());

        model.addAttribute("reportsPage", reportsPage);
        model.addAttribute("reports", reportsPage.getContent());
        model.addAttribute("summary", reportService.getSummary());
        model.addAttribute("tasks", filteredTasks);
        model.addAttribute("completedTasks", completedTasks);
        model.addAttribute("processors", processors);
        if (processorId != null) {
            processors.stream()
                    .filter(p -> processorId.equals(p.getId()))
                    .findFirst()
                    .ifPresent(p -> model.addAttribute("selectedProcessor", p));
        }
        if (processorId != null) {
            model.addAttribute("entriesByProcessor", researchEntryService.findByCreatorId(processorId));
        }
        model.addAttribute("country", country);
        model.addAttribute("client", client);
        model.addAttribute("condition", condition);
        model.addAttribute("selectedProcessorId", processorId);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", reportsPage.getTotalPages());
        model.addAttribute("loggedInUser", principal != null ? principal.getName() : "");

        return "report/report-dashboard";
    }

    @PostMapping("/tasks/create")
    public String createTask(@RequestParam String country,
                             @RequestParam(required = false) String state,
                             @RequestParam String condition) {

        Task task = new Task();
        task.setCountry(country);
        task.setCondition(condition);
        task.setState(state);

        taskService.create(task);
        return "redirect:/reports";
    }

    @PostMapping("/tasks/assign")
    public String assignTask(@RequestParam Long taskId,
                             @RequestParam Long processorUserId) {
        taskService.assign(taskId, processorUserId);
        return "redirect:/reports";
    }

    @PostMapping("/tasks/unassign")
    public String unassignTask(@RequestParam Long taskId) {
        taskService.unassign(taskId);
        return "redirect:/reports";
    }

    @PostMapping("/tasks/reassign")
    public String reassignTask(@RequestParam Long taskId,
                               @RequestParam Long processorUserId) {
        taskService.assign(taskId, processorUserId);
        return "redirect:/reports";
    }

    @PostMapping("/tasks/cancel")
    public String cancelTask(@RequestParam Long taskId) {
        taskService.unassign(taskId);
        return "redirect:/reports";
    }

    @PostMapping("/tasks/reopen")
    public String reopenTask(@RequestParam Long taskId) {
        taskService.reopen(taskId);
        return "redirect:/reports";
    }
}
