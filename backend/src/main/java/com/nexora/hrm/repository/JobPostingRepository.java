package com.nexora.hrm.repository;

import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.model.JobPosting;
import org.springframework.stereotype.Repository;

@Repository
public class JobPostingRepository extends AbstractRepository<JobPosting> {
    public JobPostingRepository(DataStore store) {
        super(store, "jobPostings", JobPosting.class);
    }
}
