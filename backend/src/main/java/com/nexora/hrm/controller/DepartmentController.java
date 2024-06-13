package com.nexora.hrm.controller;

import com.nexora.hrm.model.Department;
import com.nexora.hrm.service.DepartmentService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController extends AbstractCrudController<Department> {
    public DepartmentController(DepartmentService service) {
        super(service);
    }
}
