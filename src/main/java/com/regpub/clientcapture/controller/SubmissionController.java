
package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.ResearchSubmission;
import com.regpub.clientcapture.service.SubmissionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
    private final SubmissionService s;

    public SubmissionController(SubmissionService s) {
        this.s = s;
    }

    @PostMapping
    public ResearchSubmission submit(@RequestParam Long taskId, @RequestBody ResearchSubmission b) {
        return s.submit(taskId, b);
    }
}
