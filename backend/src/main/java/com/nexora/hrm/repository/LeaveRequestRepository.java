package com.nexora.hrm.repository;

import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.model.LeaveRequest;
import org.springframework.stereotype.Repository;

@Repository
public class LeaveRequestRepository extends AbstractRepository<LeaveRequest> {
    public LeaveRequestRepository(DataStore store) {
        super(store, "leaveRequests", LeaveRequest.class);
    }
}
