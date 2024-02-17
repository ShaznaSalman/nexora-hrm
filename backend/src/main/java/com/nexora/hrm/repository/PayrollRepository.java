package com.nexora.hrm.repository;

import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.model.Payroll;
import org.springframework.stereotype.Repository;

@Repository
public class PayrollRepository extends AbstractRepository<Payroll> {
    public PayrollRepository(DataStore store) {
        super(store, "payroll", Payroll.class);
    }
}
