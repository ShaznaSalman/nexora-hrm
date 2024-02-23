package com.nexora.hrm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    @NotBlank(message = "Username is required")
    @Pattern(regexp = "[A-Za-z0-9._-]{3,32}", message = "3-32 letters, digits, dots, dashes or underscores")
    private String username;
    @NotBlank(message = "Full name is required")
    private String fullName;
    @NotBlank
    @Pattern(regexp = "ADMIN|MANAGER|STAFF")
    private String role;
    /** Required when creating; leave blank on update to keep the current password. */
    private String password;
}
