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

