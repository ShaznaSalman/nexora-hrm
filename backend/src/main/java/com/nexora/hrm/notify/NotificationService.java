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

