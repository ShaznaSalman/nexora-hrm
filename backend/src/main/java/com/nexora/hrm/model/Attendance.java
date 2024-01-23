package com.nexora.hrm.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Attendance extends BaseEntity {
    @NotBlank(message = "Employee is required")
    private String employeeId;
    /** Display name of the linked employee, filled in by the service. */
    private String employeeName;

    @NotBlank(message = "Date is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "must be yyyy-MM-dd")
    private String date;

    private String checkIn;

    private String checkOut;

    @Pattern(regexp = "PRESENT|LATE|ABSENT|REMOTE")
    private String status;
}
