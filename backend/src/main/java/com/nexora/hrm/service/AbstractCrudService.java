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

