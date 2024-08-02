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

    @Scheduled(fixedDelayString = "${app.mail.poll-ms:30000}", initialDelay = 10000)
    public void deliver() {
        JavaMailSender sender = mail.getIfAvailable();
        for (Map<String, Object> doc : store.findAll(NotificationService.COLLECTION)) {
            if (!"PENDING".equals(doc.get("status"))) continue;
            String id = (String) doc.get("id");
            String to = (String) doc.get("to");
            if (sender == null) {
                log.info("[email not configured] To {}: {}", to, doc.get("subject"));
                doc.put("status", "LOGGED");
            } else {
                try {
                    SimpleMailMessage m = new SimpleMailMessage();
                    m.setFrom(from);
                    m.setTo(to.split(","));
                    m.setSubject((String) doc.get("subject"));
                    m.setText((String) doc.get("body"));
                    sender.send(m);
                    doc.put("status", "SENT");
                    doc.put("sentAt", Instant.now().toString());
                } catch (Exception e) {
                    log.warn("Could not send notification {}: {}", id, e.getMessage());
                    doc.put("status", "FAILED");
                    doc.put("error", e.getMessage());
                }
            }
            store.save(NotificationService.COLLECTION, id, doc);
        }
    }
}
