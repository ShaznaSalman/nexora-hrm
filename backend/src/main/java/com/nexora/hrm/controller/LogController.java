package com.nexora.hrm.controller;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.data.Paging;
import com.nexora.hrm.dto.PageResponse;
import com.nexora.hrm.notify.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Read-only views of the audit log (admins and managers) and sent alerts (admins). Newest first. */
@RestController
public class LogController {
    private final DataStore store;

    public LogController(DataStore store) {
        this.store = store;
    }

    @GetMapping("/api/audit-log")
    public PageResponse<Map<String, Object>> auditLog(@RequestParam(required = false) String q,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        return pageOf(AuditService.COLLECTION, q, page, size);
    }

    @GetMapping("/api/notifications")
    public PageResponse<Map<String, Object>> notifications(@RequestParam(required = false) String q,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        return pageOf(NotificationService.COLLECTION, q, page, size);
    }

    private PageResponse<Map<String, Object>> pageOf(String collection, String q, int page, int size) {
        int s = Math.max(1, Math.min(size, 200));
        int p = Math.max(0, page);
        if (q == null || q.isBlank()) {
            DataStore.PageResult r = store.query(collection, "createdAt", true, p * s, s);
            return new PageResponse<>(r.rows(), r.total(), p, s, (int) ((r.total() + s - 1) / s));
        }
        String needle = q.toLowerCase(Locale.ROOT);
        List<Map<String, Object>> rows = new ArrayList<>(store.findAll(collection).stream()
                .filter(d -> d.values().toString().toLowerCase(Locale.ROOT).contains(needle)).toList());
        Paging.sort(rows, "createdAt", true);
        return PageResponse.of(rows, p, s);
    }
}
