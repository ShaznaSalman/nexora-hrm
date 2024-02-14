package com.nexora.hrm.repository;

import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.model.Employee;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeRepository extends AbstractRepository<Employee> {
    public EmployeeRepository(DataStore store) {
        super(store, "employees", Employee.class);
    }
}
