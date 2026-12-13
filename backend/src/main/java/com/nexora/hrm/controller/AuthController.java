package com.nexora.hrm.controller;

import com.nexora.hrm.dto.LoginRequest;
import com.nexora.hrm.dto.PasswordChangeRequest;
import com.nexora.hrm.exception.UnauthorizedException;
import com.nexora.hrm.security.AuthUser;
import com.nexora.hrm.security.TokenService;
import com.nexora.hrm.security.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService users;
    private final TokenService tokens;

    private final boolean demoLogin;

    public AuthController(UserService users, TokenService tokens, @Value("${app.demo-login:false}") boolean demoLogin) {
        this.users = users;
        this.tokens = tokens;
        this.demoLogin = demoLogin;
    }

    /** Lets the sign-in page know whether to show the "Try the demo" button. */
    @GetMapping("/config")
    public Map<String, Object> config() {
        return Map.of("demoLogin", demoLogin);
    }

    /** One-click manager sign-in for public demos. Off unless DEMO_LOGIN=true. */
    @PostMapping("/demo")
    public Map<String, Object> demo() {
        if (!demoLogin) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        AuthUser user = users.demoAccount();
        return Map.of("token", tokens.issue(user), "user", user);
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
