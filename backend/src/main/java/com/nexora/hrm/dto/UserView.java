package com.nexora.hrm.dto;

/** A user as returned by the API: never includes the password hash. */
public record UserView(String id, String username, String fullName, String role, boolean mustChangePassword, String createdAt) {
}
