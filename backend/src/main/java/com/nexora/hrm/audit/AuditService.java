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

    public void recordChange(String action, String collection, String recordId,
                             Map<String, Object> before, Map<String, Object> after) {
        String summary;
        if (before == null) {
            summary = "Created";
        } else {
            StringJoiner changes = new StringJoiner("; ");
            TreeSet<String> keys = new TreeSet<>(before.keySet());
            keys.addAll(after.keySet());
            for (String k : keys) {
                if (IGNORED.contains(k)) continue;
                Object was = before.get(k), now = after.get(k);
                if (!Objects.equals(was, now)) changes.add(k + ": " + show(was) + " -> " + show(now));
            }
            summary = changes.length() == 0 ? "No changes" : changes.toString();
        }
        record(action, collection, recordId, summary);
    }

    public void record(String action, String collection, String recordId, String summary) {
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("createdAt", Instant.now().toString());
        doc.put("user", currentUser());
        doc.put("action", action);
        doc.put("collection", collection);
        doc.put("recordId", recordId);
        doc.put("summary", summary.length() > 1000 ? summary.substring(0, 1000) + "..." : summary);
        store.save(COLLECTION, UUID.randomUUID().toString(), doc);
    }

    /** Username of the signed-in user, or "system" for scheduled jobs and start-up. */
    public static String currentUser() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null || !a.isAuthenticated() || a instanceof AnonymousAuthenticationToken ? "system" : a.getName();
    }

    private static String show(Object v) {
        if (v == null || "".equals(v)) return "(empty)";
        String s = String.valueOf(v);
        return s.length() > 60 ? s.substring(0, 57) + "..." : s;
    }
}
