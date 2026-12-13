package com.nexora.hrm.service;

import com.nexora.hrm.model.LeaveRequest;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;

@Service
public class LeaveRequestService extends AbstractCrudService<LeaveRequest> {
    private final EmployeeRepository employeeRepository;

    public LeaveRequestService(LeaveRequestRepository repository, EmployeeRepository employeeRepository) {
        super(repository);
        this.employeeRepository = employeeRepository;
    }

    @Override
    protected void resolveReferences(LeaveRequest e) {
        e.setEmployeeName(refName(employeeRepository, e.getEmployeeId(), x -> join(x.getFirstName(), x.getLastName()), "employee"));
    }

    @Override
    protected void beforeSave(LeaveRequest e) {
        e.setDays(workingDays(e.getStartDate(), e.getEndDate()));
    }
}
