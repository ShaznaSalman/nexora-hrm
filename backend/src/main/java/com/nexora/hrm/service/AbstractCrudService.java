package com.nexora.hrm.service;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.AbstractRepository;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.data.Json;
import com.nexora.hrm.data.Paging;
import com.nexora.hrm.dto.PageResponse;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.exception.ResourceNotFoundException;
import com.nexora.hrm.model.BaseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;

/**
 * Create, update and delete each run in one transaction together with the business rules they
 * trigger (BeforeSaveEvent listeners) and the audit-log entry, so they succeed or fail together.
 */
public abstract class AbstractCrudService<T extends BaseEntity> {
    protected final AbstractRepository<T> repository;
    private ApplicationEventPublisher events;
    private AuditService audit;
    private Set<String> fields;

    protected AbstractCrudService(AbstractRepository<T> repository) {
        this.repository = repository;
    }

    @Autowired
    public void setEvents(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Autowired
    public void setAudit(AuditService audit) {
        this.audit = audit;
    }

    public AbstractRepository<T> repository() {
        return repository;
    }

    public List<T> search(String query) {
        List<T> all = repository.findAll();
        if (query == null || query.isBlank()) return all;
        String q = query.toLowerCase(Locale.ROOT);
        return all.stream().filter(e -> e.toString().toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    /**
     * Without a search term the page is read with a database query (order by + offset + limit).
     * Firestore has no substring search, so with a search term the rows are filtered here instead.
     */
    public PageResponse<T> page(String query, int page, int size, String sort, String dir) {
        int s = Math.max(1, Math.min(size, 1000));
        int p = Math.max(0, page);
        boolean noSort = sort == null || sort.isBlank();
        String field = noSort ? "createdAt" : sort;
        boolean desc = noSort || "desc".equalsIgnoreCase(dir);
        if (!fieldNames().contains(field)) throw new BadRequestException("Cannot sort by " + field);

        if (query == null || query.isBlank()) {
            DataStore.PageResult r = repository.store().query(repository.collection(), field, desc, p * s, s);
            List<T> rows = r.rows().stream().map(repository::toEntity).toList();
            return new PageResponse<>(rows, r.total(), p, s, (int) ((r.total() + s - 1) / s));
        }
        List<Map<String, Object>> rows = new ArrayList<>(search(query).stream().map(Json::toMap).toList());
        Paging.sort(rows, field, desc);
        return PageResponse.of(rows.stream().map(repository::toEntity).toList(), p, s);
    }

    public T findById(String id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(repository.collection(), id));
    }

    public T create(T entity) {
        return repository.inTransaction(() -> {
            entity.setId(null);
            entity.setCreatedAt(null);
            prepare(entity, null);
            T saved = repository.save(entity);
            audit("CREATE", saved, null);
            return saved;
        });
    }

    public T update(String id, T entity) {
        return repository.inTransaction(() -> {
            T existing = findById(id);
            entity.setId(id);
            entity.setCreatedAt(existing.getCreatedAt());
            prepare(entity, existing);
            T saved = repository.save(entity);
            audit("UPDATE", saved, existing);
            return saved;
        });
    }

    /** Saves a record keeping its id (used for demo data and imports). */
    public T importRecord(T entity) {
        return repository.inTransaction(() -> {
            prepare(entity, null);
            T saved = repository.save(entity);
            audit("IMPORT", saved, null);
            return saved;
        });
    }

    public void delete(String id) {
        repository.inTransaction(() -> {
            findById(id);
            repository.deleteById(id);
            if (audit != null) audit.record("DELETE", repository.collection(), id, "Deleted");
            return null;
        });
    }

    public String exportCsv(String query) {
        List<Map<String, Object>> rows = search(query).stream().map(Json::toMap).toList();
        LinkedHashSet<String> headers = new LinkedHashSet<>(List.of("id"));
        headers.addAll(fieldNames());
        StringBuilder sb = new StringBuilder(String.join(",", headers)).append("\r\n");
        for (Map<String, Object> r : rows) {
            StringJoiner line = new StringJoiner(",");
            headers.forEach(h -> line.add(csv(r.get(h))));
            sb.append(line).append("\r\n");
        }
        return sb.toString();
    }

    private void prepare(T entity, T previous) {
        resolveReferences(entity);
        if (events != null) events.publishEvent(new BeforeSaveEvent<>(entity, previous));
        beforeSave(entity);
    }

    private void audit(String action, T now, T before) {
        if (audit != null) {
            audit.recordChange(action, repository.collection(), now.getId(), before == null ? null : Json.toMap(before), Json.toMap(now));
        }
    }

    /** Property names of the entity: the only fields the API lets you sort by. */
    private Set<String> fieldNames() {
        if (fields == null) {
            try {
                fields = new LinkedHashSet<>(Json.toMap(repository.entityType().getDeclaredConstructor().newInstance()).keySet());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        return fields;
    }

    /** Checks linked record ids and copies their display names onto the record. */
    protected void resolveReferences(T entity) {
    }

    /** Hook for derived fields. */
    protected void beforeSave(T entity) {
    }

    protected static <R extends BaseEntity> String refName(AbstractRepository<R> repo, String id,
                                                           Function<R, String> display, String label) {
        if (id == null || id.isBlank()) return null;
        return repo.findById(id).map(display)
                .orElseThrow(() -> new BadRequestException("Unknown " + label + ": " + id));
    }

    protected static String join(String... parts) {
        StringJoiner j = new StringJoiner(" ");
        for (String p : parts) if (p != null && !p.isBlank()) j.add(p);
        return j.toString();
    }

    protected static double nz(Double d) {
        return d == null ? 0 : d;
    }

    protected static Integer daysBetween(String start, String end) {
        try {
            return (int) ChronoUnit.DAYS.between(LocalDate.parse(start), LocalDate.parse(end)) + 1;
        } catch (Exception e) {
            return null;
        }
    }

    /** Monday-to-Friday days from start to end inclusive (public holidays are not excluded). */
    public static Integer workingDays(String start, String end) {
        try {
            LocalDate s = LocalDate.parse(start), e = LocalDate.parse(end);
            if (e.isBefore(s)) return null;
            int n = 0;
            for (LocalDate d = s; !d.isAfter(e); d = d.plusDays(1)) {
                if (d.getDayOfWeek().getValue() < 6) n++;
            }
            return n;
        } catch (Exception ex) {
            return null;
        }
    }

    private static String csv(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v);
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) s = "'" + s; // keep spreadsheet formulas from running
        boolean quote = s.contains(",") || s.contains("\"") || s.contains("\n") || s.startsWith("'");
        return quote ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
}
