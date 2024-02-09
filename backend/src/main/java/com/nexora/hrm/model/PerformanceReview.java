package com.nexora.hrm.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PerformanceReview extends BaseEntity {
    @NotBlank(message = "Employee is required")
    private String employeeId;
    /** Display name of the linked employee, filled in by the service. */
    private String employeeName;

    private String reviewer;

    private String period;

    @Min(1)
    @Max(5)
    private Integer rating;

    private String comments;
}
