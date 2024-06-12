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

    @GetMapping
    public Map<String, Object> dashboard() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("departments", summarize(departmentRepository.findAll(), null, x -> x.getBudget() == null ? 0 : x.getBudget().doubleValue()));
        stats.put("employees", summarize(employeeRepository.findAll(), x -> x.getStatus(), x -> x.getSalary() == null ? 0 : x.getSalary().doubleValue()));
        stats.put("attendance", summarize(attendanceRepository.findAll(), x -> x.getStatus(), null));
        stats.put("leaveRequests", summarize(leaveRequestRepository.findAll(), x -> x.getStatus(), null));
        stats.put("payroll", summarize(payrollRepository.findAll(), x -> x.getStatus(), x -> x.getNetPay() == null ? 0 : x.getNetPay().doubleValue()));
        stats.put("jobPostings", summarize(jobPostingRepository.findAll(), x -> x.getStatus(), null));
        stats.put("performanceReviews", summarize(performanceReviewRepository.findAll(), null, null));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("dataStore", dataStore.backendName());
        body.put("collections", stats);
        return body;
    }

    private static <T> Map<String, Object> summarize(List<T> rows, Function<T, String> groupBy, ToDoubleFunction<T> sumBy) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("count", rows.size());
        if (groupBy != null) {
            Map<String, Long> groups = new TreeMap<>();
            rows.forEach(r -> groups.merge(Optional.ofNullable(groupBy.apply(r)).orElse("UNSET"), 1L, Long::sum));
            s.put("breakdown", groups);
        }
        if (sumBy != null) s.put("total", rows.stream().mapToDouble(sumBy).sum());
        return s;
    }
}
