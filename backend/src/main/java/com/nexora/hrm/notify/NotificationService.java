package com.nexora.hrm.notify;

import com.nexora.hrm.data.DataStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Queues email alerts in the "notifications" collection (an outbox). Queuing happens inside the
 * business transaction, so an alert exists only if the change that caused it was saved; MailOutbox
 * sends them afterwards.
 */
@Service
public class NotificationService {
    public static final String COLLECTION = "notifications";
    private final DataStore store;
    private final List<String> team;

    public NotificationService(DataStore store, @Value("${app.alerts.recipients:}") String recipients) {
        this.store = store;
        this.team = Arrays.stream(recipients.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    /** Alert for the operations team (ALERT_EMAILS). */
    public void notifyTeam(String type, String subject, String body) {
        queue(String.join(",", team), type, subject, body);
    }

    /** Alert for one person, copied to the team. */
    public void notifyPerson(String email, String type, String subject, String body) {
        LinkedHashSet<String> to = new LinkedHashSet<>();
        if (email != null && !email.isBlank()) to.add(email.trim());
        to.addAll(team);
        queue(String.join(",", to), type, subject, body);
    }

    private void queue(String to, String type, String subject, String body) {
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("createdAt", Instant.now().toString());
        doc.put("type", type);
        doc.put("to", to);
        doc.put("subject", subject);
        doc.put("body", body);
        doc.put("status", to.isBlank() ? "NO_RECIPIENT" : "PENDING");
        store.save(COLLECTION, UUID.randomUUID().toString(), doc);
    }
}
