package com.nexora.hrm.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Employee extends BaseEntity {
    @NotBlank(message = "Emp Code is required")
    private String employeeCode;

    @NotBlank(message = "First Name is required")
    private String firstName;

    private String lastName;

    @Email
    private String email;

    private String departmentId;
    /** Display name of the linked department, filled in by the service. */
    private String departmentName;

    private String position;

    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "must be yyyy-MM-dd")
    private String hireDate;

    @PositiveOrZero
    private Double salary;

    @PositiveOrZero
    private Integer annualLeaveDays;

    @Pattern(regexp = "ACTIVE|ON_LEAVE|PROBATION|TERMINATED")
    private String status;
}
