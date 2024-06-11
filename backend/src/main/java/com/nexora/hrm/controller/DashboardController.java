package com.nexora.hrm.controller;

import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.repository.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DataStore dataStore;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final PayrollRepository payrollRepository;
    private final JobPostingRepository jobPostingRepository;
    private final PerformanceReviewRepository performanceReviewRepository;

    public DashboardController(DataStore dataStore,
                               DepartmentRepository departmentRepository,
                               EmployeeRepository employeeRepository,
                               AttendanceRepository attendanceRepository,
                               LeaveRequestRepository leaveRequestRepository,
                               PayrollRepository payrollRepository,
                               JobPostingRepository jobPostingRepository,
                               PerformanceReviewRepository performanceReviewRepository) {
        this.dataStore = dataStore;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.attendanceRepository = attendanceRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.payrollRepository = payrollRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.performanceReviewRepository = performanceReviewRepository;
    }

