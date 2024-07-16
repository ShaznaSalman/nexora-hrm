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

    public List<Map<String, Object>> list(String collection, String recordId) {
        requireRecord(collection, recordId);
        return store.findAll(COLLECTION).stream()
                .filter(a -> collection.equals(a.get("collection")) && recordId.equals(a.get("recordId")))
                .sorted(Comparator.comparing(a -> String.valueOf(a.get("createdAt")), Comparator.reverseOrder()))
                .toList();
    }

    public Map<String, Object> upload(String collection, String recordId, MultipartFile file) {
        requireRecord(collection, recordId);
        if (file == null || file.isEmpty()) throw new BadRequestException("Choose a file to upload");
        if (file.getSize() > MAX_BYTES) throw new BadRequestException("Files can be at most 10 MB");
        String name = cleanName(file.getOriginalFilename());
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        String type = TYPES.get(ext);
        if (type == null) throw new BadRequestException("File type not allowed. Allowed: " + String.join(", ", new TreeSet<>(TYPES.keySet())));

        String id = UUID.randomUUID().toString();
        String path = collection + "/" + recordId + "/" + id;
        try {
            files.put(path, file.getBytes(), type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("createdAt", Instant.now().toString());
        doc.put("collection", collection);
        doc.put("recordId", recordId);
        doc.put("fileName", name);
        doc.put("contentType", type);
        doc.put("size", file.getSize());
        doc.put("storagePath", path);
        doc.put("uploadedBy", AuditService.currentUser());
        store.inTransaction(() -> {
            store.save(COLLECTION, id, doc);
            audit.record("ATTACH", collection, recordId, "Attached " + name);
            return null;
        });
        doc.put("id", id);
        return doc;
    }

    public Download download(String id) {
        Map<String, Object> doc = find(id);
        return new Download((String) doc.get("fileName"), (String) doc.get("contentType"), files.get((String) doc.get("storagePath")));
    }

    public void delete(String id) {
        Map<String, Object> doc = find(id);
        store.inTransaction(() -> {
            store.delete(COLLECTION, id);
            audit.record("DETACH", (String) doc.get("collection"), (String) doc.get("recordId"), "Removed " + doc.get("fileName"));
            return null;
        });
        files.delete((String) doc.get("storagePath"));
    }

    private Map<String, Object> find(String id) {
        return store.findById(COLLECTION, id).orElseThrow(() -> new ResourceNotFoundException("Attachment", id));
    }

    private void requireRecord(String collection, String recordId) {
        AbstractRepository<? extends BaseEntity> repo = repositories.stream()
                .filter(r -> r.collection().equals(collection)).findFirst()
                .orElseThrow(() -> new BadRequestException("Unknown module: " + collection));
        if (repo.findById(recordId).isEmpty()) throw new ResourceNotFoundException(collection, recordId);
    }

    private static String cleanName(String original) {
        String name = original == null ? "file" : original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("[^A-Za-z0-9._ -]", "_").trim();
        return name.isEmpty() ? "file" : name.substring(0, Math.min(name.length(), 120));
    }
}
