package com.nexora.hrm.security;

import com.nexora.hrm.audit.AuditService;
import com.nexora.hrm.data.DataStore;
import com.nexora.hrm.dto.PageResponse;
import com.nexora.hrm.dto.UserRequest;
import com.nexora.hrm.dto.UserView;
import com.nexora.hrm.exception.BadRequestException;
import com.nexora.hrm.exception.ConflictException;
import com.nexora.hrm.exception.ResourceNotFoundException;
import com.nexora.hrm.exception.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Application users, stored in the "users" collection with BCrypt password hashes.
 * New users, and users whose password an admin resets, must choose their own password at next
 * sign-in. Five wrong passwords in a row lock the username for 5 minutes.
 */
@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private static final String COLLECTION = "users";
    public static final int MIN_PASSWORD = 8;
    static final int MAX_FAILURES = 5;
    static final long LOCK_MILLIS = 5 * 60 * 1000;
    private final DataStore store;
    private final PasswordEncoder encoder;
    private final AuditService audit;
    private final Map<String, Failures> failures = new ConcurrentHashMap<>();

    private record Failures(int count, long lockedUntil) {
    }

    public UserService(DataStore store, PasswordEncoder encoder, AuditService audit) {
        this.store = store;
        this.encoder = encoder;
        this.audit = audit;
    }

    public AuthUser authenticate(String username, String password) {
        String key = normalize(username);
        Failures f = failures.get(key);
        if (f != null && f.lockedUntil() > System.currentTimeMillis()) {
            throw new UnauthorizedException("Too many failed attempts. Try again in a few minutes.");
        }
        Optional<Map<String, Object>> user = findByUsername(key)
                .filter(u -> password != null && encoder.matches(password, (String) u.get("passwordHash")));
        if (user.isEmpty()) {
            int count = (f == null ? 0 : f.count()) + 1;
            boolean lock = count >= MAX_FAILURES;
            failures.put(key, new Failures(lock ? 0 : count, lock ? System.currentTimeMillis() + LOCK_MILLIS : 0));
            throw new UnauthorizedException("Invalid username or password");
        }
        failures.remove(key);
        return toAuthUser(user.get());
    }

    public AuthUser changePassword(String username, String currentPassword, String newPassword) {
        Map<String, Object> doc = findByUsername(normalize(username)).orElseThrow(() -> new UnauthorizedException("Unknown user"));
        if (currentPassword == null || !encoder.matches(currentPassword, (String) doc.get("passwordHash"))) {
            throw new BadRequestException("Current password is wrong");
        }
        checkStrength(newPassword);
        if (newPassword.equals(currentPassword)) throw new BadRequestException("Choose a password different from the current one");
        doc.put("passwordHash", encoder.encode(newPassword));
        doc.put("mustChangePassword", false);
        String id = (String) doc.get("id");
        store.inTransaction(() -> {
            store.save(COLLECTION, id, doc);
            audit.record("PASSWORD", COLLECTION, id, "Password changed");
            return null;
        });
        return toAuthUser(doc);
    }

    public PageResponse<UserView> list(String q, int page, int size) {
        String query = q == null ? "" : q.toLowerCase(Locale.ROOT);
        List<UserView> all = store.findAll(COLLECTION).stream()
                .map(UserService::toView)
                .filter(u -> query.isBlank() || (u.username() + " " + u.fullName() + " " + u.role()).toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing(UserView::username))
                .toList();
        return PageResponse.of(all, page, size);
    }

    public UserView create(UserRequest req) {
        return create(req, true);
    }

    private UserView create(UserRequest req, boolean mustChange) {
        if (findByUsername(normalize(req.getUsername())).isPresent()) throw new ConflictException("Username already taken: " + req.getUsername());
        checkStrength(req.getPassword());
        Map<String, Object> doc = new HashMap<>();
        String id = UUID.randomUUID().toString();
        doc.put("createdAt", Instant.now().toString());
        apply(doc, req);
        doc.put("mustChangePassword", mustChange);
        store.inTransaction(() -> {
            store.save(COLLECTION, id, doc);
            audit.record("CREATE", COLLECTION, id, "User " + doc.get("username") + " (" + req.getRole() + ")");
            return null;
        });
        doc.put("id", id);
        return toView(doc);
    }

    public UserView update(String id, UserRequest req) {
        Map<String, Object> doc = store.findById(COLLECTION, id).orElseThrow(() -> new ResourceNotFoundException("User", id));
        findByUsername(normalize(req.getUsername())).filter(other -> !id.equals(other.get("id")))
                .ifPresent(other -> { throw new ConflictException("Username already taken: " + req.getUsername()); });
        boolean reset = req.getPassword() != null && !req.getPassword().isBlank();
        if (reset) checkStrength(req.getPassword());
        String before = doc.get("username") + " (" + doc.get("role") + ")";
        apply(doc, req);
        if (reset) doc.put("mustChangePassword", true);
        store.inTransaction(() -> {
            store.save(COLLECTION, id, doc);
            audit.record("UPDATE", COLLECTION, id, "User " + before + " -> " + doc.get("username") + " (" + doc.get("role") + ")"
                    + (reset ? "; password reset" : ""));
            return null;
        });
        return toView(doc);
    }

    public void delete(String id, String currentUsername) {
        Map<String, Object> doc = store.findById(COLLECTION, id).orElseThrow(() -> new ResourceNotFoundException("User", id));
        if (Objects.equals(doc.get("username"), currentUsername)) throw new ConflictException("You cannot delete your own account");
        store.inTransaction(() -> {
            store.delete(COLLECTION, id);
            audit.record("DELETE", COLLECTION, id, "User " + doc.get("username"));
            return null;
        });
    }

    /**
     * First start only. Development: three demo accounts. Production: a single "admin" whose
     * password comes from ADMIN_INITIAL_PASSWORD (or is generated and logged once), and who must
     * change it at first sign-in.
     */
    public void createDefaultAccountsIfEmpty(boolean demoAccounts, String initialAdminPassword) {
        if (!store.findAll(COLLECTION).isEmpty()) return;
        if (demoAccounts) {
            create(new UserRequest("admin", "System Administrator", "ADMIN", "admin123"), false);
            create(new UserRequest("manager", "Department Manager", "MANAGER", "manager123"), false);
            create(new UserRequest("staff", "Staff Member", "STAFF", "staff123"), false);
            log.warn("Development mode: created demo accounts admin/admin123, manager/manager123, staff/staff123.");
            return;
        }
        String password = initialAdminPassword;
        if (password == null || password.isBlank()) {
            password = randomPassword();
            log.warn("Created user 'admin' with one-time password: {} (you will be asked to change it at first sign-in)", password);
        } else {
            log.info("Created user 'admin' with the password from ADMIN_INITIAL_PASSWORD (change required at first sign-in)");
        }
        create(new UserRequest("admin", "System Administrator", "ADMIN", password), true);
    }

    /** Signs in the shared "demo" manager account, creating it on first use. Only reachable when DEMO_LOGIN=true. */
    public AuthUser demoAccount() {
        return findByUsername("demo").map(UserService::toAuthUser).orElseGet(() -> {
            create(new UserRequest("demo", "Demo Manager", "MANAGER", randomPassword()), false);
            return findByUsername("demo").map(UserService::toAuthUser).orElseThrow();
        });
    }

    private void apply(Map<String, Object> doc, UserRequest req) {
        doc.put("username", normalize(req.getUsername()));
        doc.put("fullName", req.getFullName());
        doc.put("role", req.getRole());
        if (req.getPassword() != null && !req.getPassword().isBlank()) doc.put("passwordHash", encoder.encode(req.getPassword()));
    }

    private static void checkStrength(String password) {
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new BadRequestException("Password must be at least " + MIN_PASSWORD + " characters");
        }
    }

    private static String randomPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }

    private static String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private Optional<Map<String, Object>> findByUsername(String normalized) {
        return store.findAll(COLLECTION).stream().filter(d -> normalized.equals(d.get("username"))).findFirst();
    }

    private static AuthUser toAuthUser(Map<String, Object> d) {
        return new AuthUser((String) d.get("username"), (String) d.get("fullName"), (String) d.get("role"),
                Boolean.TRUE.equals(d.get("mustChangePassword")));
    }

    private static UserView toView(Map<String, Object> d) {
        return new UserView((String) d.get("id"), (String) d.get("username"), (String) d.get("fullName"),
                (String) d.get("role"), Boolean.TRUE.equals(d.get("mustChangePassword")), (String) d.get("createdAt"));
    }
}
