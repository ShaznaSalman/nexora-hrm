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

