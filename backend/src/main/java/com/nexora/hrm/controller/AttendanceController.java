package com.nexora.hrm.controller;

import com.nexora.hrm.model.Attendance;
import com.nexora.hrm.service.AttendanceService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController extends AbstractCrudController<Attendance> {
    public AttendanceController(AttendanceService service) {
        super(service);
    }
}
