package com.nexora.hrm.repository;

import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.model.PerformanceReview;
import org.springframework.stereotype.Repository;

@Repository
public class PerformanceReviewRepository extends AbstractRepository<PerformanceReview> {
    public PerformanceReviewRepository(DataStore store) {
        super(store, "performanceReviews", PerformanceReview.class);
    }
}
