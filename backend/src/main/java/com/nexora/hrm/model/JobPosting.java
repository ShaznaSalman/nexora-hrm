package com.nexora.hrm.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class JobPosting extends BaseEntity {
    @NotBlank(message = "Job Title is required")
    private String title;

    private String departmentId;
    /** Display name of the linked department, filled in by the service. */
    private String departmentName;

    private String location;

    @PositiveOrZero
    private Integer openings;

    @PositiveOrZero
    private Integer applicants;

    @Pattern(regexp = "OPEN|INTERVIEWING|FILLED|CLOSED")
    private String status;
}
