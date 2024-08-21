package com.nexora.hrm.rules;

import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.exception.ConflictException;
import com.nexora.hrm.model.Employee;
import com.nexora.hrm.model.LeaveRequest;
import com.nexora.hrm.notify.NotificationService;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.LeaveRequestRepository;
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
 * - while approved leave covers today the employee is ON_LEAVE, and goes back to ACTIVE after.
 *   This is applied when leave is approved or withdrawn, at start-up, and every night;
 * - the employee is emailed when their request is approved or rejected.
 */
@Component
public class LeaveRules {
    private final LeaveRequestRepository leaves;
    private final EmployeeRepository employees;
    private final NotificationService notifications;

    public LeaveRules(LeaveRequestRepository leaves, EmployeeRepository employees, NotificationService notifications) {
        this.leaves = leaves;
        this.employees = employees;
        this.notifications = notifications;
    }

