package com.nexora.hrm.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class LeaveRequest extends BaseEntity {
    @NotBlank(message = "Employee is required")
    private String employeeId;
    /** Display name of the linked employee, filled in by the service. */
    private String employeeName;

    @Pattern(regexp = "ANNUAL|SICK|CASUAL|MATERNITY|UNPAID")
    private String type;

    @NotBlank(message = "Start is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "must be yyyy-MM-dd")
    private String startDate;

    @NotBlank(message = "End is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "must be yyyy-MM-dd")
    private String endDate;

    private Integer days;

    @Pattern(regexp = "PENDING|APPROVED|REJECTED")
    private String status;

    private String reason;
}
