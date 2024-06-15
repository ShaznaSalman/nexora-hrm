package com.nexora.hrm.controller;

import com.nexora.hrm.model.Employee;
import com.nexora.hrm.service.EmployeeService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController extends AbstractCrudController<Employee> {
    public EmployeeController(EmployeeService service) {
        super(service);
    }
}
