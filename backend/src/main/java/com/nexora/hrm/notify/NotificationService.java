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

