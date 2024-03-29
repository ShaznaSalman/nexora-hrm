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

import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Application users, stored in the "users" collection with BCrypt password hashes.
 * New users, and users whose password an admin resets, must choose their own password at next
 * sign-in. Five wrong passwords in a row lock the username for 5 minutes.
 */
@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private static final String COLLECTION = "users";
    public static final int MIN_PASSWORD = 8;
    static final int MAX_FAILURES = 5;
    static final long LOCK_MILLIS = 5 * 60 * 1000;
    private final DataStore store;
    private final PasswordEncoder encoder;
    private final AuditService audit;
    private final Map<String, Failures> failures = new ConcurrentHashMap<>();

    private record Failures(int count, long lockedUntil) {
    }

