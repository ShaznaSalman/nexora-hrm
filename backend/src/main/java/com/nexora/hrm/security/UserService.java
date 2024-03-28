package com.nexora.hrm.security;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.dto.PageResponse;
import com.nexora.hrm.dto.UserRequest;
import com.nexora.hrm.dto.UserView;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.exception.ConflictException;
import com.nexora.hrm.exception.ResourceNotFoundException;
import com.nexora.hrm.exception.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

