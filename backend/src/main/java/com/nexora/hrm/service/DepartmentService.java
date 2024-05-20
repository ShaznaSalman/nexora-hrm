package com.nexora.hrm.service;

import com.nexora.hrm.model.Department;

import com.nexora.hrm.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

@Service
public class DepartmentService extends AbstractCrudService<Department> {

    public DepartmentService(DepartmentRepository repository) {
        super(repository);
    }
}
