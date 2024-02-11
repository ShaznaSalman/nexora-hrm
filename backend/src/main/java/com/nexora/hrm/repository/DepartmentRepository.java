package com.nexora.hrm.repository;

import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.model.Department;
import org.springframework.stereotype.Repository;

@Repository
public class DepartmentRepository extends AbstractRepository<Department> {
    public DepartmentRepository(DataStore store) {
        super(store, "departments", Department.class);
    }
}
