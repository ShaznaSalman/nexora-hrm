package com.nexora.hrm.controller;

import com.nexora.hrm.model.PerformanceReview;
import com.nexora.hrm.service.PerformanceReviewService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/performance-reviews")
public class PerformanceReviewController extends AbstractCrudController<PerformanceReview> {
    public PerformanceReviewController(PerformanceReviewService service) {
        super(service);
    }
}
