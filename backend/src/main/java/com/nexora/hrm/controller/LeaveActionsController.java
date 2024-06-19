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

    public LeaveActionsController(LeaveRequestService leaves, DataStore store, AuditService audit) {
        this.leaves = leaves;
        this.store = store;
        this.audit = audit;
    }

    @PostMapping("/{id}/approve")
    public LeaveRequest approve(@PathVariable String id) {
        return decide(id, "APPROVED");
    }

    @PostMapping("/{id}/reject")
    public LeaveRequest reject(@PathVariable String id) {
        return decide(id, "REJECTED");
    }

    private LeaveRequest decide(String id, String status) {
        return store.inTransaction(() -> {
            LeaveRequest leave = leaves.findById(id);
            if (!"PENDING".equals(leave.getStatus())) throw new ConflictException("Only pending requests can be approved or rejected");
            leave.setStatus(status);
            LeaveRequest saved = leaves.update(id, leave);
            audit.record("ACTION", "leaveRequests", id, status.charAt(0) + status.substring(1).toLowerCase() + " leave for " + saved.getEmployeeName());
            return saved;
        });
    }
}
