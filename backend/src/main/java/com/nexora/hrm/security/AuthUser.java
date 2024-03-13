package com.nexora.hrm.security;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.security.Principal;

/** The signed-in user, as carried inside a token. */
public record AuthUser(String username, String fullName, String role, boolean mustChangePassword) implements Principal {

    @Override
    @JsonIgnore
    public String getName() {
        return username;
    }
}
