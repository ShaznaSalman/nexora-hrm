package com.nexora.hrm.controller;

import com.nexora.hrm.dto.LoginRequest;
import com.nexora.hrm.dto.PasswordChangeRequest;
import com.nexora.hrm.exception.UnauthorizedException;
import com.nexora.hrm.security.AuthUser;
import com.nexora.hrm.security.TokenService;
import com.nexora.hrm.security.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService users;
    private final TokenService tokens;

    public AuthController(UserService users, TokenService tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest req) {
        AuthUser user = users.authenticate(req.username(), req.password());
        return Map.of("token", tokens.issue(user), "user", user);
    }

    @GetMapping("/me")
    public AuthUser me(@AuthenticationPrincipal AuthUser user) {
        return user;
    }

    /** Changes the signed-in user's password and returns a fresh token. */
    @PostMapping("/password")
    public Map<String, Object> changePassword(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody PasswordChangeRequest req) {
        if (user == null) throw new UnauthorizedException("Sign in first");
        AuthUser updated = users.changePassword(user.username(), req.currentPassword(), req.newPassword());
        return Map.of("token", tokens.issue(updated), "user", updated);
    }
}
