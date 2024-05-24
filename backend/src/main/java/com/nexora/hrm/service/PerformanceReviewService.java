package com.nexora.hrm.service;

import com.nexora.hrm.model.PerformanceReview;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.PerformanceReviewRepository;
import org.springframework.stereotype.Service;

@Service
public class PerformanceReviewService extends AbstractCrudService<PerformanceReview> {
    private final EmployeeRepository employeeRepository;

    public PerformanceReviewService(PerformanceReviewRepository repository, EmployeeRepository employeeRepository) {
        super(repository);
        this.employeeRepository = employeeRepository;
    }

    @Override
    protected void resolveReferences(PerformanceReview e) {
        e.setEmployeeName(refName(employeeRepository, e.getEmployeeId(), x -> join(x.getFirstName(), x.getLastName()), "employee"));
    }
}
