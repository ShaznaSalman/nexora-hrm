package com.nexora.hrm.controller;

import com.nexora.hrm.dto.PageResponse;
import com.nexora.hrm.model.BaseEntity;
import com.nexora.hrm.service.AbstractCrudService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

public abstract class AbstractCrudController<T extends BaseEntity> {
    protected final AbstractCrudService<T> service;

    protected AbstractCrudController(AbstractCrudService<T> service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<T> list(@RequestParam(required = false) String q,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "20") int size,
                                @RequestParam(required = false) String sort,
                                @RequestParam(defaultValue = "asc") String dir) {
        return service.page(q, page, size, sort, dir);
    }

