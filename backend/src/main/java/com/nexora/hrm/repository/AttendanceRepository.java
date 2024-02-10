package com.nexora.hrm.repository;

import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.model.Attendance;
import org.springframework.stereotype.Repository;

@Repository
public class AttendanceRepository extends AbstractRepository<Attendance> {
    public AttendanceRepository(DataStore store) {
        super(store, "attendance", Attendance.class);
    }
}
