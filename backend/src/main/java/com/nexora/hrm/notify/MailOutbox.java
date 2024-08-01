package com.nexora.hrm.notify;

import com.nexora.hrm.data.DataStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

/**
 * Sends queued notifications. With SMTP configured (SPRING_MAIL_HOST etc.) they are emailed;
 * without it they are written to the log and marked LOGGED, so nothing is lost in development.
 */
@Component
public class MailOutbox {
    private static final Logger log = LoggerFactory.getLogger(MailOutbox.class);
    private final DataStore store;
    private final ObjectProvider<JavaMailSender> mail;
    private final String from;

    public MailOutbox(DataStore store, ObjectProvider<JavaMailSender> mail, @Value("${app.mail.from:no-reply@nexora.local}") String from) {
        this.store = store;
        this.mail = mail;
        this.from = from;
    }

