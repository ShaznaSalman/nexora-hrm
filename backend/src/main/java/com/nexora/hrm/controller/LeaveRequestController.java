package com.nexora.hrm.controller;

import com.nexora.hrm.model.LeaveRequest;
import com.nexora.hrm.service.LeaveRequestService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController extends AbstractCrudController<LeaveRequest> {
    public LeaveRequestController(LeaveRequestService service) {
        super(service);
    }
}
