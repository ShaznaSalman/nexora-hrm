package com.nexora.hrm.service;

import com.nexora.hrm.model.JobPosting;
import com.nexora.hrm.repository.DepartmentRepository;
import com.nexora.hrm.repository.JobPostingRepository;
import org.springframework.stereotype.Service;

@Service
public class JobPostingService extends AbstractCrudService<JobPosting> {
    private final DepartmentRepository departmentRepository;

    public JobPostingService(JobPostingRepository repository, DepartmentRepository departmentRepository) {
        super(repository);
        this.departmentRepository = departmentRepository;
    }

    @Override
    protected void resolveReferences(JobPosting e) {
        e.setDepartmentName(refName(departmentRepository, e.getDepartmentId(), x -> x.getName(), "department"));
    }
}
