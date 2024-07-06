package com.nexora.hrm.audit;

import com.nexora.hrm.data.DataStore;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Records who changed what and when in the "auditLog" collection. Called inside the same
 * transaction as the change, so a change and its log entry are saved together.
 */
@Service
public class AuditService {
    public static final String COLLECTION = "auditLog";
    private static final Set<String> IGNORED = Set.of("id", "createdAt", "updatedAt");
    private final DataStore store;

    public AuditService(DataStore store) {
        this.store = store;
    }

