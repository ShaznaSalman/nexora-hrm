package com.nexora.hrm.service;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.data.Json;
import com.nexora.hrm.data.Paging;
import com.nexora.hrm.dto.PageResponse;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.exception.ResourceNotFoundException;
import com.nexora.hrm.model.BaseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;

/**
 * Create, update and delete each run in one transaction together with the business rules they
 * trigger (BeforeSaveEvent listeners) and the audit-log entry, so they succeed or fail together.
 */
public abstract class AbstractCrudService<T extends BaseEntity> {
    protected final AbstractRepository<T> repository;
    private ApplicationEventPublisher events;
    private AuditService audit;
    private Set<String> fields;

    protected AbstractCrudService(AbstractRepository<T> repository) {
        this.repository = repository;
    }

    @Autowired
    public void setEvents(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Autowired
    public void setAudit(AuditService audit) {
        this.audit = audit;
    }

    public AbstractRepository<T> repository() {
        return repository;
    }

    public List<T> search(String query) {
        List<T> all = repository.findAll();
        if (query == null || query.isBlank()) return all;
        String q = query.toLowerCase(Locale.ROOT);
        return all.stream().filter(e -> e.toString().toLowerCase(Locale.ROOT).contains(q)).toList();
    }

