package com.nexora.hrm.controller;

import com.nexora.hrm.model.JobPosting;
import com.nexora.hrm.service.JobPostingService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/job-postings")
public class JobPostingController extends AbstractCrudController<JobPosting> {
    public JobPostingController(JobPostingService service) {
        super(service);
    }
}
