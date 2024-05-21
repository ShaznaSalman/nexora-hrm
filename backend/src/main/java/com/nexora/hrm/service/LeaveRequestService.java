package com.nexora.hrm.service;

import com.nexora.hrm.model.LeaveRequest;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;

@Service
public class LeaveRequestService extends AbstractCrudService<LeaveRequest> {
    private final EmployeeRepository employeeRepository;

