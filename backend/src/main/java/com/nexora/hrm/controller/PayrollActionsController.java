package com.nexora.hrm.controller;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.model.Employee;
import com.nexora.hrm.model.Payroll;
import com.nexora.hrm.report.PdfBuilder;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.service.PayrollService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/payroll")
public class PayrollActionsController {
    /** Employee EPF contribution in Sri Lanka. */
    static final double EPF_RATE = 0.08;
    private final PayrollService payroll;
    private final EmployeeRepository employees;
    private final DataStore store;
    private final AuditService audit;

    public PayrollActionsController(PayrollService payroll, EmployeeRepository employees, DataStore store, AuditService audit) {
        this.payroll = payroll;
        this.employees = employees;
        this.store = store;
        this.audit = audit;
    }

