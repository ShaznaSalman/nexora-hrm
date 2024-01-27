package com.nexora.hrm.model;

import lombok.Data;

@Data
public abstract class BaseEntity {
    private String id;
    private String createdAt;
    private String updatedAt;
}
