package com.nexora.hrm.files;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.exception.ResourceNotFoundException;
import com.nexora.hrm.model.BaseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.*;

/** Files attached to any record (receipts, contracts, CVs...). Metadata in Firestore, bytes in the FileStore. */
@Service
public class AttachmentService {
    public static final String COLLECTION = "attachments";
    public static final long MAX_BYTES = 10 * 1024 * 1024;
    private static final Map<String, String> TYPES = Map.ofEntries(
            Map.entry("pdf", "application/pdf"),
            Map.entry("png", "image/png"),
            Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"),
            Map.entry("gif", "image/gif"),
            Map.entry("webp", "image/webp"),
            Map.entry("txt", "text/plain"),
            Map.entry("csv", "text/csv"),
            Map.entry("doc", "application/msword"),
            Map.entry("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            Map.entry("xls", "application/vnd.ms-excel"),
            Map.entry("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

    private final DataStore store;
    private final FileStore files;
    private final List<AbstractRepository<? extends BaseEntity>> repositories;
    private final AuditService audit;

    public AttachmentService(DataStore store, FileStore files,
                             List<AbstractRepository<? extends BaseEntity>> repositories, AuditService audit) {
        this.store = store;
        this.files = files;
        this.repositories = repositories;
        this.audit = audit;
    }

    public record Download(String fileName, String contentType, byte[] data) {
    }

