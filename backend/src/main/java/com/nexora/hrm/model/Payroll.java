package com.nexora.hrm.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Payroll extends BaseEntity {
    @NotBlank(message = "Employee is required")
    private String employeeId;
    /** Display name of the linked employee, filled in by the service. */
    private String employeeName;

    @NotBlank(message = "Period (YYYY-MM) is required")
    @Pattern(regexp = "\\d{4}-\\d{2}", message = "invalid format")
    private String period;

    @PositiveOrZero
    private Double basic;

    @PositiveOrZero
    private Double allowances;

    @PositiveOrZero
    private Double deductions;

    private Double netPay;

    @Pattern(regexp = "DRAFT|PROCESSED|PAID")
    private String status;
}
