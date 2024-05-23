package com.nexora.hrm.service;

import com.nexora.hrm.model.Payroll;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.PayrollRepository;
import org.springframework.stereotype.Service;

@Service
public class PayrollService extends AbstractCrudService<Payroll> {
    private final EmployeeRepository employeeRepository;

    public PayrollService(PayrollRepository repository, EmployeeRepository employeeRepository) {
        super(repository);
        this.employeeRepository = employeeRepository;
    }

    @Override
    protected void resolveReferences(Payroll e) {
        e.setEmployeeName(refName(employeeRepository, e.getEmployeeId(), x -> join(x.getFirstName(), x.getLastName()), "employee"));
    }

    @Override
    protected void beforeSave(Payroll e) {
        e.setNetPay(nz(e.getBasic()) + nz(e.getAllowances()) - nz(e.getDeductions()));
    }
}
