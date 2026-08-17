
package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.ResearchContact;
import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.ResearchEntryRepository;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import com.regpub.clientcapture.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class AdminDashboardController {

    private final TaskService taskService;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ResearchEntryRepository researchEntryRepository;

    public AdminDashboardController(TaskService taskService,
                                    TaskRepository taskRepository,
                                    UserRepository userRepository,
                                    ResearchEntryRepository researchEntryRepository) {
        this.taskService = taskService;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.researchEntryRepository = researchEntryRepository;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalTasks", taskService.count());
        model.addAttribute("newTasks", taskService.countByStatus(TaskStatus.NEW));
        model.addAttribute("assignedTasks", taskService.countByStatus(TaskStatus.ASSIGNED));
        model.addAttribute("inProgressTasks", taskService.countByStatus(TaskStatus.IN_PROGRESS));
        model.addAttribute("completedTasks", taskService.countByStatus(TaskStatus.FINISHED));
        return "admin/dashboard";
    }

    @GetMapping("/admin/api/dashboard-stats")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> dashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        List<Task> allTasks = taskRepository.findAll();
        List<User> allUsers = userRepository.findAll();
        List<ResearchEntry> allEntries = researchEntryRepository.findAllByOrderByCreatedAtDesc();

        // 1. Tasks by Country (top 10)
        Map<String, Long> tasksByCountry = allTasks.stream()
                .filter(t -> t.getCountry() != null && !t.getCountry().isBlank())
                .collect(Collectors.groupingBy(Task::getCountry, Collectors.counting()));
        stats.put("tasksByCountry", sortAndLimit(tasksByCountry, 10));

        // 2. Tasks by Condition (top 10)
        Map<String, Long> tasksByCondition = allTasks.stream()
                .filter(t -> t.getCondition() != null && !t.getCondition().isBlank())
                .collect(Collectors.groupingBy(Task::getCondition, Collectors.counting()));
        stats.put("tasksByCondition", sortAndLimit(tasksByCondition, 10));

        // 3. Tasks per Processor (stacked by status)
        Map<String, Map<String, Long>> tasksPerProcessor = new LinkedHashMap<>();
        allTasks.stream()
                .filter(t -> t.getAssignedTo() != null)
                .collect(Collectors.groupingBy(
                        t -> t.getAssignedTo().getFullName(),
                        Collectors.groupingBy(t -> t.getStatus().name(), Collectors.counting())
                ))
                .entrySet().stream()
                .sorted((a, b) -> Long.compare(
                        b.getValue().values().stream().mapToLong(Long::longValue).sum(),
                        a.getValue().values().stream().mapToLong(Long::longValue).sum()))
                .limit(10)
                .forEach(e -> tasksPerProcessor.put(e.getKey(), e.getValue()));
        stats.put("tasksPerProcessor", tasksPerProcessor);

        // 4. Average Time to Complete per Processor (in hours)
        Map<String, Double> avgTimePerProcessor = new LinkedHashMap<>();
        allTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.FINISHED && t.getAssignedTo() != null
                        && t.getAssignedAt() != null && t.getEndAt() != null)
                .collect(Collectors.groupingBy(t -> t.getAssignedTo().getFullName()))
                .forEach((name, tasks) -> {
                    double avg = tasks.stream()
                            .mapToLong(t -> Duration.between(t.getAssignedAt(), t.getEndAt()).toHours())
                            .average().orElse(0);
                    avgTimePerProcessor.put(name, Math.round(avg * 10.0) / 10.0);
                });
        stats.put("avgTimePerProcessor", avgTimePerProcessor);

        // 5. Users by Role
        Map<String, Long> usersByRole = allUsers.stream()
                .filter(u -> u.getRole() != null)
                .collect(Collectors.groupingBy(u -> u.getRole().toUpperCase(), Collectors.counting()));
        stats.put("usersByRole", usersByRole);

        // 6. Research Entries per Processor (top 10)
        Map<String, Long> entriesPerProcessor = allEntries.stream()
                .filter(e -> e.getCreatedBy() != null)
                .collect(Collectors.groupingBy(e -> e.getCreatedBy().getFullName(), Collectors.counting()));
        stats.put("entriesPerProcessor", sortAndLimit(entriesPerProcessor, 10));

        // 7. Companies by Size
        Map<String, Long> companiesBySize = allEntries.stream()
                .filter(e -> e.getCompanySize() != null && !e.getCompanySize().isBlank())
                .collect(Collectors.groupingBy(ResearchEntry::getCompanySize, Collectors.counting()));
        stats.put("companiesBySize", companiesBySize);

        // 8. Top Therapeutic Areas (top 10)
        Map<String, Long> therapeuticAreas = allEntries.stream()
                .filter(e -> e.getTherapeuticAreas() != null && !e.getTherapeuticAreas().isBlank())
                .collect(Collectors.groupingBy(ResearchEntry::getTherapeuticAreas, Collectors.counting()));
        stats.put("therapeuticAreas", sortAndLimit(therapeuticAreas, 10));

        // 9. Contacts by Designation (top 10)
        Map<String, Long> contactsByDesignation = allEntries.stream()
                .filter(e -> e.getContacts() != null)
                .flatMap(e -> e.getContacts().stream())
                .filter(c -> c.getDesignation() != null && !c.getDesignation().isBlank())
                .collect(Collectors.groupingBy(ResearchContact::getDesignation, Collectors.counting()));
        stats.put("contactsByDesignation", sortAndLimit(contactsByDesignation, 10));

        return ResponseEntity.ok(stats);
    }

    private Map<String, Long> sortAndLimit(Map<String, Long> map, int limit) {
        return map.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }
}
