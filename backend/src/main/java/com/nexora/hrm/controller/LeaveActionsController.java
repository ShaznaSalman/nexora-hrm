package com.nexora.hrm.controller;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.exception.ConflictException;
import com.nexora.hrm.model.LeaveRequest;
import com.nexora.hrm.service.LeaveRequestService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leave-requests")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class LeaveActionsController {
    private final LeaveRequestService leaves;
    private final DataStore store;
    private final AuditService audit;

