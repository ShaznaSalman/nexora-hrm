package com.nexora.hrm.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Department extends BaseEntity {
    @NotBlank(message = "Name is required")
    private String name;

    private String head;

    private String location;

    @PositiveOrZero
    private Double budget;
}
