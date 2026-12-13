package com.nexora.hrm.rules;

import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.exception.ConflictException;
import com.nexora.hrm.model.Employee;
import com.nexora.hrm.model.LeaveRequest;
import com.nexora.hrm.notify.NotificationService;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.LeaveRequestRepository;
import com.nexora.hrm.service.AbstractCrudService;
import com.nexora.hrm.service.BeforeSaveEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Leave rules:
 * - the end date can't be before the start date;
 * - an employee can't have two approved leaves that overlap;
 * - approved annual leave in a calendar year can't exceed the employee's entitlement (default 14 working days);
 * - while approved leave covers today the employee is ON_LEAVE, and goes back to ACTIVE after.
 *   This is applied when leave is approved or withdrawn, at start-up, and every night;
 * - the employee is emailed when their request is approved or rejected.
 */
@Component
public class LeaveRules {
    static final int DEFAULT_ANNUAL_DAYS = 14;
    private final LeaveRequestRepository leaves;
    private final EmployeeRepository employees;
    private final NotificationService notifications;

    public LeaveRules(LeaveRequestRepository leaves, EmployeeRepository employees, NotificationService notifications) {
        this.leaves = leaves;
        this.employees = employees;
        this.notifications = notifications;
    }

    @EventListener
    public void beforeSave(BeforeSaveEvent<?> event) {
        if (!(event.entity() instanceof LeaveRequest leave)) return;
        LeaveRequest prev = (LeaveRequest) event.previous();
        LocalDate start = parse(leave.getStartDate());
        LocalDate end = parse(leave.getEndDate());
        if (start != null && end != null && end.isBefore(start)) throw new BadRequestException("End date is before start date");

        boolean approving = "APPROVED".equals(leave.getStatus());
        boolean wasApproved = prev != null && "APPROVED".equals(prev.getStatus());
        if (approving) {
            boolean overlaps = leaves.findAll().stream()
                    .filter(o -> "APPROVED".equals(o.getStatus()))
                    .filter(o -> !Objects.equals(o.getId(), leave.getId()))
                    .filter(o -> Objects.equals(o.getEmployeeId(), leave.getEmployeeId()))
                    .anyMatch(o -> overlaps(start, end, parse(o.getStartDate()), parse(o.getEndDate())));
            if (overlaps) throw new ConflictException("This overlaps another approved leave for " + leave.getEmployeeName());
            if ("ANNUAL".equals(leave.getType()) && start != null && end != null) {
                Integer allowance = employees.findById(leave.getEmployeeId()).map(Employee::getAnnualLeaveDays).orElse(null);
                int entitlement = allowance == null ? DEFAULT_ANNUAL_DAYS : allowance;
                int used = leaves.findAll().stream()
                        .filter(o -> "APPROVED".equals(o.getStatus()) && "ANNUAL".equals(o.getType()))
                        .filter(o -> !Objects.equals(o.getId(), leave.getId()))
                        .filter(o -> Objects.equals(o.getEmployeeId(), leave.getEmployeeId()))
                        .filter(o -> parse(o.getStartDate()) != null && parse(o.getStartDate()).getYear() == start.getYear())
                        .mapToInt(o -> days(o.getStartDate(), o.getEndDate())).sum();
                int requested = days(leave.getStartDate(), leave.getEndDate());
                if (used + requested > entitlement) {
                    throw new ConflictException("Only " + Math.max(0, entitlement - used) + " annual leave day(s) left in " + start.getYear()
                            + " for " + leave.getEmployeeName() + " (requested " + requested + ")");
                }
            }
        }
        boolean decided = ("APPROVED".equals(leave.getStatus()) || "REJECTED".equals(leave.getStatus()))
                && (prev == null || !leave.getStatus().equals(prev.getStatus()));
        if (decided) {
            String email = employees.findById(leave.getEmployeeId()).map(Employee::getEmail).orElse(null);
            String verdict = leave.getStatus().toLowerCase();
            notifications.notifyPerson(email, "LEAVE_" + leave.getStatus(), "Your leave request was " + verdict,
                    "Hello " + leave.getEmployeeName() + ",\n\nYour " + (leave.getType() == null ? "" : leave.getType().toLowerCase() + " ")
                            + "leave from " + leave.getStartDate() + " to " + leave.getEndDate() + " was " + verdict + ".");
        }
        LocalDate today = LocalDate.now();
        if (approving && covers(leave, today)) setStatus(leave.getEmployeeId(), "ON_LEAVE");
        else if (wasApproved && !approving && covers(prev, today)) setStatus(prev.getEmployeeId(), "ACTIVE");
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 5 0 * * *")
    public void syncEmployeeStatuses() {
        LocalDate today = LocalDate.now();
        List<LeaveRequest> current = leaves.findAll().stream()
                .filter(l -> "APPROVED".equals(l.getStatus()) && covers(l, today)).toList();
        for (Employee e : employees.findAll()) {
            boolean away = current.stream().anyMatch(l -> e.getId().equals(l.getEmployeeId()));
            if (away && "ACTIVE".equals(e.getStatus())) setStatus(e.getId(), "ON_LEAVE");
            if (!away && "ON_LEAVE".equals(e.getStatus())) setStatus(e.getId(), "ACTIVE");
        }
    }

    private void setStatus(String employeeId, String status) {
        employees.findById(employeeId).ifPresent(e -> {
            if ("TERMINATED".equals(e.getStatus()) || "PROBATION".equals(e.getStatus()) && "ACTIVE".equals(status)) return;
            e.setStatus(status);
            employees.save(e);
        });
    }

    private static boolean covers(LeaveRequest l, LocalDate day) {
        LocalDate s = parse(l.getStartDate()), e = parse(l.getEndDate());
        return s != null && e != null && !day.isBefore(s) && !day.isAfter(e);
    }

    private static boolean overlaps(LocalDate s1, LocalDate e1, LocalDate s2, LocalDate e2) {
        return s1 != null && e1 != null && s2 != null && e2 != null && !s1.isAfter(e2) && !s2.isAfter(e1);
    }

    private static int days(String start, String end) {
        Integer n = AbstractCrudService.workingDays(start, end);
        return n == null ? 0 : n;
    }

    private static LocalDate parse(String d) {
        try {
            return d == null ? null : LocalDate.parse(d);
        } catch (Exception e) {
            return null;
        }
    }
}
