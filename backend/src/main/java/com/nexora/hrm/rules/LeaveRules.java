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

