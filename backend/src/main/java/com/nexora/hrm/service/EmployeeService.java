package com.nexora.hrm.service;

import com.nexora.hrm.model.Employee;
import com.nexora.hrm.repository.DepartmentRepository;
import com.nexora.hrm.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService extends AbstractCrudService<Employee> {
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository repository, DepartmentRepository departmentRepository) {
        super(repository);
        this.departmentRepository = departmentRepository;
    }

    @Override
    protected void resolveReferences(Employee e) {
        e.setDepartmentName(refName(departmentRepository, e.getDepartmentId(), x -> x.getName(), "department"));
    }
}
