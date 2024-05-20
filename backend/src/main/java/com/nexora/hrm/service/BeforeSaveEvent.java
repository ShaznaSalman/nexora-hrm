package com.nexora.hrm.service;

import com.nexora.hrm.model.BaseEntity;

/**
 * Published synchronously before any record is saved, so business rules in other modules can
 * react or veto (by throwing). previous is null when the record is new.
 */
public record BeforeSaveEvent<T extends BaseEntity>(T entity, T previous) {

    public boolean isNew() {
        return previous == null;
    }
}
