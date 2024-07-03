package com.nexora.hrm.controller;

import com.nexora.hrm.dto.PageResponse;
import com.nexora.hrm.dto.UserRequest;
import com.nexora.hrm.dto.UserView;
import com.nexora.hrm.security.AuthUser;
import com.nexora.hrm.security.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** User administration. Restricted to ADMIN in SecurityConfig. */
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public PageResponse<UserView> list(@RequestParam(required = false) String q,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return users.list(q, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserView create(@Valid @RequestBody UserRequest req) {
        return users.create(req);
    }

    @PutMapping("/{id}")
    public UserView update(@PathVariable String id, @Valid @RequestBody UserRequest req) {
        return users.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, @AuthenticationPrincipal AuthUser me) {
        users.delete(id, me == null ? null : me.username());
    }
}
