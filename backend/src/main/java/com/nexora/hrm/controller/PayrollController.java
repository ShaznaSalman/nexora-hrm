package com.nexora.hrm.controller;

import com.nexora.hrm.model.Payroll;
import com.nexora.hrm.service.PayrollService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController extends AbstractCrudController<Payroll> {
    public PayrollController(PayrollService service) {
        super(service);
    }
}
