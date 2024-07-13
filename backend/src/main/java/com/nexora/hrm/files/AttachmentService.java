package com.nexora.hrm.files;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.exception.ResourceNotFoundException;
import com.nexora.hrm.model.BaseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

