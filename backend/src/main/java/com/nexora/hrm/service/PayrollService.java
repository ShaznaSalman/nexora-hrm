package com.nexora.hrm.service;

import com.nexora.hrm.model.Payroll;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.PayrollRepository;
import org.springframework.stereotype.Service;

@Service
public class PayrollService extends AbstractCrudService<Payroll> {
    private final EmployeeRepository employeeRepository;

