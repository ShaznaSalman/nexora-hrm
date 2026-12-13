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
        List<Map<String, Object>> charts = new ArrayList<>();
        charts.add(chart("Headcount by department", "bars", false, employeeRepository.findAll(), x -> x.getDepartmentName(), x -> 1, false));
        charts.add(chart("Payroll cost by month", "columns", true, payrollRepository.findAll(), x -> x.getPeriod(), x -> x.getNetPay() == null ? 0 : x.getNetPay().doubleValue(), true));
        charts.add(chart("Leave by type", "donut", false, leaveRequestRepository.findAll(), x -> x.getType(), x -> 1, false));
        charts.add(chart("Open positions by status", "bars", false, jobPostingRepository.findAll(), x -> x.getStatus(), x -> x.getOpenings() == null ? 0 : x.getOpenings().doubleValue(), false));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("dataStore", dataStore.backendName());
        body.put("collections", stats);
        body.put("charts", charts);
        return body;
    }

    /** One chart: label/value pairs. Month series are in date order, everything else largest first. */
    private static <T> Map<String, Object> chart(String title, String type, boolean money, List<T> rows,
                                                 Function<T, String> label, ToDoubleFunction<T> value, boolean byLabel) {
        Map<String, Double> totals = new LinkedHashMap<>();
        rows.forEach(r -> totals.merge(Optional.ofNullable(label.apply(r)).filter(l -> !l.isBlank()).orElse("Unspecified"),
                value.applyAsDouble(r), Double::sum));
        List<Map<String, Object>> data = new ArrayList<>();
        totals.forEach((l, v) -> data.add(Map.of("label", l, "value", v)));
        data.sort(byLabel
                ? Comparator.comparing(d -> (String) d.get("label"))
                : Comparator.comparing((Map<String, Object> d) -> (Double) d.get("value")).reversed());
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("title", title);
        c.put("type", type);
        c.put("money", money);
        c.put("data", data);
        return c;
    }

    private static String month(String date) {
        return date == null || date.length() < 7 ? null : date.substring(0, 7);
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
