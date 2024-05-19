package com.nexora.hrm.service;

import com.nexora.hrm.model.Attendance;
import com.nexora.hrm.repository.EmployeeRepository;
import com.nexora.hrm.repository.AttendanceRepository;
import org.springframework.stereotype.Service;

@Service
public class AttendanceService extends AbstractCrudService<Attendance> {
    private final EmployeeRepository employeeRepository;

    public AttendanceService(AttendanceRepository repository, EmployeeRepository employeeRepository) {
        super(repository);
        this.employeeRepository = employeeRepository;
    }

    @Override
    protected void resolveReferences(Attendance e) {
        e.setEmployeeName(refName(employeeRepository, e.getEmployeeId(), x -> join(x.getFirstName(), x.getLastName()), "employee"));
    }
}
